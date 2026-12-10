package com.seatlock.payment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PaymentIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-alpine");

    @Autowired
    MockMvc mockMvc;

    @Test
    void charge_success_returns201Succeeded() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":1,"amount":100.00,"idempotencyKey":"p-1","simulatedOutcome":"SUCCESS"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.bookingId").value(1));
    }

    @Test
    void charge_failure_returns201Failed() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":2,"amount":100.00,"idempotencyKey":"p-2","simulatedOutcome":"FAILURE"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("FAILED"));
    }

    @Test
    void charge_idempotentReplay_returns200() throws Exception {
        String body = """
                {"bookingId":3,"amount":50.00,"idempotencyKey":"p-3","simulatedOutcome":"SUCCESS"}
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(MockMvcResultMatchers.status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.bookingId").value(3));
    }

    @Test
    void charge_invalidAmount_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":4,"amount":0,"idempotencyKey":"p-4"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }
}