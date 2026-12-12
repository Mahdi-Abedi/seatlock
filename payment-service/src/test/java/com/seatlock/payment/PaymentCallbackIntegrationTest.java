package com.seatlock.payment;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;


@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PaymentCallbackIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    static WireMockServer wireMock = new WireMockServer(0);
    @Autowired
    MockMvc mockMvc;

    @BeforeAll
    static void start() {
        wireMock.start();
    }

    @AfterAll
    static void stop() {
        wireMock.stop();
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("booking.base-url", () -> "http://localhost:" + wireMock.port());
    }

    @AfterEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void success_callsConfirm() throws Exception {
        wireMock.stubFor(WireMock.post(WireMock.urlEqualTo("/api/v1/bookings/1/confirm"))
                .willReturn(WireMock.ok()));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":1,"amount":100.00,"idempotencyKey":"cb-1","simulatedOutcome":"SUCCESS"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated());

        wireMock.verify(1, WireMock.postRequestedFor(WireMock.urlEqualTo("/api/v1/bookings/1/confirm")));
    }

    @Test
    void failure_callsCancel() throws Exception {
        wireMock.stubFor(WireMock.post(WireMock.urlEqualTo("/api/v1/bookings/2/cancel"))
                .willReturn(WireMock.ok()));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":2,"amount":50.00,"idempotencyKey":"cb-2","simulatedOutcome":"FAILURE"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated());

        wireMock.verify(1, WireMock.postRequestedFor(WireMock.urlEqualTo("/api/v1/bookings/2/cancel")));
    }

    @Test
    void idempotentReplay_doesNotCallCallback() throws Exception {
        String body = """
                {"bookingId":3,"amount":50.00,"idempotencyKey":"cb-3","simulatedOutcome":"SUCCESS"}
                """;
        wireMock.stubFor(WireMock.post(WireMock.urlEqualTo("/api/v1/bookings/3/confirm")).willReturn(WireMock.ok()));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(MockMvcResultMatchers.status().isCreated());
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/payments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(MockMvcResultMatchers.status().isOk());

        // Only the first (new) charge triggers a callback.
        wireMock.verify(1, WireMock.postRequestedFor(WireMock.urlEqualTo("/api/v1/bookings/3/confirm")));
    }
}