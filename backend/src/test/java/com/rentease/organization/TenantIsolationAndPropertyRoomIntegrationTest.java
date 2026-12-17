package com.rentease.organization;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentease.auth.User;
import com.rentease.auth.UserRepository;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterBusinessRequest;
import com.rentease.organization.dto.CreateStaffRequest;
import com.rentease.organization.dto.UpdateOrganizationSettingsRequest;
import com.rentease.property.PropertyType;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.room.dto.RoomRequest;
import com.rentease.security.AuthenticatedUser;
import com.rentease.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TenantIsolationAndPropertyRoomIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Test
    void enforcesTenantIsolationAndRolePermissionsAcrossSettingsStaffPropertiesAndRooms() throws Exception {
        String orgAToken = registerAndGetToken("Alpha PG", "Owner A", "9000000001", "ownera@alpha.in");
        String orgBToken = registerAndGetToken("Beta PG", "Owner B", "9000000002", "ownerb@beta.in");

        // Owner A updates UPI settings
        UpdateOrganizationSettingsRequest settingsReq = new UpdateOrganizationSettingsRequest(
                "Alpha Men's PG",
                "9000000001",
                "ownera@alpha.in",
                "alphapg@upi",
                "Alpha PG Trust"
        );
        mockMvc.perform(put("/api/organization/settings")
                        .header("Authorization", "Bearer " + orgAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(settingsReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.upiId").value("alphapg@upi"));

        // Owner A creates a property and room with 2 beds
        PropertyRequest propReq = new PropertyRequest("Block 1", "BTM Layout", "Bengaluru", PropertyType.PG);
        MvcResult propRes = mockMvc.perform(post("/api/properties")
                        .header("Authorization", "Bearer " + orgAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(propReq)))
                .andExpect(status().isCreated())
                .andReturn();

        UUID orgAPropertyId = UUID.fromString(
                objectMapper.readTree(propRes.getResponse().getContentAsString())
                        .path("data").path("id").asText()
        );

        RoomRequest roomReq = new RoomRequest(orgAPropertyId, "101", 1, 2, new BigDecimal("8000.00"), true);
        mockMvc.perform(post("/api/rooms")
                        .header("Authorization", "Bearer " + orgAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roomReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.beds.length()").value(2));

        // Owner B cannot see Org A's properties or rooms or modify Org A's property
        mockMvc.perform(get("/api/properties")
                        .header("Authorization", "Bearer " + orgBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));

        mockMvc.perform(put("/api/properties/" + orgAPropertyId)
                        .header("Authorization", "Bearer " + orgBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(propReq)))
                .andExpect(status().isNotFound());

        // Owner A creates a Manager; Manager can list properties/rooms but cannot access /staff
        CreateStaffRequest staffReq = new CreateStaffRequest("Manager A", "9000000003", "mgr@alpha.in", "Pass12345");
        mockMvc.perform(post("/api/organization/staff")
                        .header("Authorization", "Bearer " + orgAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(staffReq)))
                .andExpect(status().isCreated());

        MvcResult mgrLoginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("mgr@alpha.in", "Pass12345"))))
                .andExpect(status().isOk())
                .andReturn();

        String mgrToken = objectMapper.readTree(mgrLoginRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/rooms")
                        .header("Authorization", "Bearer " + mgrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        mockMvc.perform(get("/api/organization/staff")
                        .header("Authorization", "Bearer " + mgrToken))
                .andExpect(status().isForbidden());

        // Super Admin can list all organizations; regular owner cannot
        mockMvc.perform(get("/api/admin/organizations")
                        .header("Authorization", "Bearer " + orgAToken))
                .andExpect(status().isForbidden());

        User admin = new User("Platform Admin", "admin@rentease.in", "9999999999", passwordEncoder.encode("AdminPass123"));
        admin.setPlatformAdmin(true);
        admin = userRepository.save(admin);

        String adminToken = jwtService.generateToken(
                new AuthenticatedUser(admin.getId(), null, admin.getEmail(), "SUPER_ADMIN", true)
        );
        mockMvc.perform(get("/api/admin/organizations")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    private String registerAndGetToken(String business, String owner, String phone, String email) throws Exception {
        RegisterBusinessRequest req = new RegisterBusinessRequest(business, owner, phone, email, "StrongPass123");
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.path("data").path("accessToken").asText();
    }
}
