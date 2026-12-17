package com.rentease.rent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentease.allocation.dto.CheckoutRequest;
import com.rentease.allocation.dto.CreateAllocationRequest;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterBusinessRequest;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ResidentRentPaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullLifecycleAllocationDuplicatePreventionIdempotentRentPaymentAndPdfReceipt() throws Exception {
        // 1. Register PG owner
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterBusinessRequest(
                                "Sunrise PG", "Vikram", "9888800001", "vikram@sunrise.in", "Pass12345"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String ownerToken = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // 2. Create property + 1-bed room
        MvcResult propRes = mockMvc.perform(post("/api/properties")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PropertyRequest("Main Block", "Koramangala", "Bengaluru", PropertyType.PG))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID propertyId = extractId(propRes);

        MvcResult roomRes = mockMvc.perform(post("/api/rooms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RoomRequest(propertyId, "101", 1, 1, new BigDecimal("8500.00"), true))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID bedId = UUID.fromString(
                objectMapper.readTree(roomRes.getResponse().getContentAsString())
                        .path("data").path("beds").get(0).path("id").asText()
        );

        // 3. Create 2 residents (first with portal login)
        MvcResult res1 = mockMvc.perform(post("/api/residents")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateResidentRequest(
                                "Rahul K", "9888800002", "rahul@resident.in", "9888800099",
                                "AADHAAR_LAST4", "1234", true, "ResPass123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID resident1Id = extractId(res1);

        MvcResult res2 = mockMvc.perform(post("/api/residents")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateResidentRequest(
                                "Kiran M", "9888800003", null, null, null, null, false, null
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID resident2Id = extractId(res2);

        // 4. Allocate resident1 to bed; duplicate bed allocation for resident2 must fail with 409
        MvcResult allocRes = mockMvc.perform(post("/api/allocations")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateAllocationRequest(
                                resident1Id, bedId, new BigDecimal("8500.00"), new BigDecimal("10000.00"), LocalDate.now()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID allocationId = extractId(allocRes);

        mockMvc.perform(post("/api/allocations")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateAllocationRequest(
                                resident2Id, bedId, new BigDecimal("8500.00"), new BigDecimal("10000.00"), LocalDate.now()
                        ))))
                .andExpect(status().isConflict());

        // 5. Generate monthly rent twice -> idempotent (createdCount=1 then createdCount=0, skippedCount=1)
        GenerateRentInvoicesRequest genReq = new GenerateRentInvoicesRequest("2026-12", LocalDate.of(2026, 12, 5));
        mockMvc.perform(post("/api/rent/invoices/generate")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createdCount").value(1))
                .andExpect(jsonPath("$.data.skippedCount").value(0));

        MvcResult genSecond = mockMvc.perform(post("/api/rent/invoices/generate")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createdCount").value(0))
                .andExpect(jsonPath("$.data.skippedCount").value(1))
                .andReturn();

        UUID invoiceId = UUID.fromString(
                objectMapper.readTree(genSecond.getResponse().getContentAsString())
                        .path("data").path("invoices").get(0).path("id").asText()
        );

        // 6. Record payment and download PDF receipt as resident
        MvcResult payRes = mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RecordPaymentRequest(
                                invoiceId, new BigDecimal("8500.00"), PaymentMethod.UPI,
                                "UTR123456", LocalDate.now(), "Paid via GPay"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.receiptNumber").isNotEmpty())
                .andReturn();
        UUID paymentId = extractId(payRes);

        MvcResult resLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("rahul@resident.in", "ResPass123"))))
                .andExpect(status().isOk())
                .andReturn();
        String residentToken = objectMapper.readTree(resLogin.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/rent/my-invoices")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("PAID"));

        MvcResult pdfRes = mockMvc.perform(get("/api/payments/" + paymentId + "/receipt")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        assertTrue(pdfRes.getResponse().getContentAsByteArray().length > 500);

        // 7. Checkout resident1 -> bed becomes available again for resident2
        mockMvc.perform(post("/api/allocations/" + allocationId + "/checkout")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CheckoutRequest(LocalDate.now()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ENDED"));

        mockMvc.perform(post("/api/allocations")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateAllocationRequest(
                                resident2Id, bedId, new BigDecimal("8500.00"), new BigDecimal("10000.00"), LocalDate.now()
                        ))))
                .andExpect(status().isCreated());
    }

    private UUID extractId(MvcResult result) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(json.path("data").path("id").asText());
    }
}
