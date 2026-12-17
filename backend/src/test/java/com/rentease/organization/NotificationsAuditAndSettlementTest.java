package com.rentease.organization;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentease.allocation.dto.CheckoutRequest;
import com.rentease.allocation.dto.CreateAllocationRequest;
import com.rentease.allocation.dto.NoticeRequest;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterBusinessRequest;
import com.rentease.property.PropertyType;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.rent.dto.GenerateRentInvoicesRequest;
import com.rentease.resident.dto.CreateResidentRequest;
import com.rentease.room.dto.RoomRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class NotificationsAuditAndSettlementTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void noticePeriodDepositSettlementNotificationsAndAuditLogsWorkEndToEnd() throws Exception {
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterBusinessRequest(
                                "Lotus PG", "Sagar", "9666600001", "sagar@lotus.in", "Pass12345"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String ownerToken = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        MvcResult propRes = mockMvc.perform(post("/api/properties")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PropertyRequest("Lotus Annex", "Indiranagar", "Bengaluru", PropertyType.PG))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID propertyId = extractId(propRes);

        MvcResult roomRes = mockMvc.perform(post("/api/rooms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RoomRequest(propertyId, "301", 3, 1, new BigDecimal("7500.00"), true))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID bedId = UUID.fromString(
                objectMapper.readTree(roomRes.getResponse().getContentAsString())
                        .path("data").path("beds").get(0).path("id").asText()
        );

        MvcResult resResult = mockMvc.perform(post("/api/residents")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateResidentRequest(
                                "Manoj R", "9666600002", "manoj@resident.in", null, null, null, true, "ResPass123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID residentId = extractId(resResult);

        MvcResult allocRes = mockMvc.perform(post("/api/allocations")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateAllocationRequest(
                                residentId, bedId, new BigDecimal("7500.00"), new BigDecimal("10000.00"), LocalDate.now()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID allocationId = extractId(allocRes);

        // Give notice
        LocalDate expectedOut = LocalDate.now().plusDays(15);
        mockMvc.perform(post("/api/allocations/" + allocationId + "/notice")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new NoticeRequest(expectedOut))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.expectedCheckoutDate").value(expectedOut.toString()));

        // Generate rent invoice -> creates notification for resident
        mockMvc.perform(post("/api/rent/invoices/generate")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GenerateRentInvoicesRequest("2026-12", LocalDate.of(2026, 12, 5)))))
                .andExpect(status().isOk());

        MvcResult resLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("manoj@resident.in", "ResPass123"))))
                .andExpect(status().isOk())
                .andReturn();
        String residentToken = objectMapper.readTree(resLogin.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].read").value(false));

        mockMvc.perform(patch("/api/notifications/read-all")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isOk());

        // Checkout with deposit deduction -> refund = 10000 - 1500 = 8500
        mockMvc.perform(post("/api/allocations/" + allocationId + "/checkout")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CheckoutRequest(LocalDate.now(), new BigDecimal("1500.00"), "Painting & cleaning"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deductionAmount").value(1500.0))
                .andExpect(jsonPath("$.data.refundAmount").value(8500.0));

        // Audit logs visible to owner, forbidden to resident
        mockMvc.perform(get("/api/organization/audit-logs")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").isNotEmpty());

        mockMvc.perform(get("/api/organization/audit-logs")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isForbidden());
    }

    private UUID extractId(MvcResult result) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(json.path("data").path("id").asText());
    }
}
