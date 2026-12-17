package com.rentease.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentease.allocation.dto.CreateAllocationRequest;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterBusinessRequest;
import com.rentease.expense.ExpenseCategory;
import com.rentease.expense.dto.CreateExpenseRequest;
import com.rentease.maintenance.MaintenancePriority;
import com.rentease.maintenance.MaintenanceStatus;
import com.rentease.maintenance.dto.CreateMaintenanceRequest;
import com.rentease.maintenance.dto.UpdateMaintenanceStatusRequest;
import com.rentease.payment.PaymentMethod;
import com.rentease.payment.dto.RecordPaymentRequest;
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
import java.time.YearMonth;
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
class OperationsAndDashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void maintenanceExpenseAndDashboardReportsAggregateAccurately() throws Exception {
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterBusinessRequest(
                                "Metro PG", "Karthik", "9777700001", "karthik@metro.in", "Pass12345"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String ownerToken = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        MvcResult propRes = mockMvc.perform(post("/api/properties")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PropertyRequest("Metro Block", "HSR Layout", "Bengaluru", PropertyType.PG))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID propId = extractId(propRes);

        MvcResult roomRes = mockMvc.perform(post("/api/rooms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RoomRequest(propId, "201", 2, 2, new BigDecimal("9000.00"), true))))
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
                                "Arun S", "9777700002", "arun@resident.in", null, null, null, true, "ResPass123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID residentId = extractId(resResult);

        mockMvc.perform(post("/api/allocations")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateAllocationRequest(
                                residentId, bedId, new BigDecimal("9000.00"), new BigDecimal("10000.00"), LocalDate.now()
                        ))))
                .andExpect(status().isCreated());

        // Resident logs in and files a complaint
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("arun@resident.in", "ResPass123"))))
                .andExpect(status().isOk())
                .andReturn();
        String residentToken = objectMapper.readTree(loginRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        MvcResult complaintRes = mockMvc.perform(post("/api/maintenance/my")
                        .header("Authorization", "Bearer " + residentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateMaintenanceRequest(
                                null, null, null, "Fan not working", "Ceiling fan makes noise", MaintenancePriority.HIGH
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID complaintId = extractId(complaintRes);

        // Resident cannot access owner expenses or dashboard
        mockMvc.perform(get("/api/expenses")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isForbidden());

        // Owner records expense and collects partial rent
        mockMvc.perform(post("/api/expenses")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateExpenseRequest(
                                propId, ExpenseCategory.ELECTRICITY, new BigDecimal("2500.00"), LocalDate.now(), "BESCOM bill"
                        ))))
                .andExpect(status().isCreated());

        String currentMonth = YearMonth.now().toString();
        MvcResult genRes = mockMvc.perform(post("/api/rent/invoices/generate")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GenerateRentInvoicesRequest(currentMonth, LocalDate.now().plusDays(5)))))
                .andExpect(status().isOk())
                .andReturn();
        UUID invoiceId = UUID.fromString(
                objectMapper.readTree(genRes.getResponse().getContentAsString())
                        .path("data").path("invoices").get(0).path("id").asText()
        );

        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RecordPaymentRequest(
                                invoiceId, new BigDecimal("4500.00"), PaymentMethod.UPI,
                                "UTR999", LocalDate.now(), "Half paid"
                        ))))
                .andExpect(status().isCreated());

        // Verify live dashboard summary
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalBeds").value(2))
                .andExpect(jsonPath("$.data.occupiedBeds").value(1))
                .andExpect(jsonPath("$.data.availableBeds").value(1))
                .andExpect(jsonPath("$.data.openComplaints").value(1))
                .andExpect(jsonPath("$.data.collectionPercentage").value(50));

        // Resolve complaint and verify reports
        mockMvc.perform(patch("/api/maintenance/" + complaintId + "/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateMaintenanceStatusRequest(MaintenanceStatus.RESOLVED, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED"));

        mockMvc.perform(get("/api/dashboard/reports")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCollectedAllTime").value(4500.0))
                .andExpect(jsonPath("$.data.totalExpensesAllTime").value(2500.0))
                .andExpect(jsonPath("$.data.netOperatingIncome").value(2000.0))
                .andExpect(jsonPath("$.data.occupancyRatePercent").value(50));
    }

    private UUID extractId(MvcResult result) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(json.path("data").path("id").asText());
    }
}
