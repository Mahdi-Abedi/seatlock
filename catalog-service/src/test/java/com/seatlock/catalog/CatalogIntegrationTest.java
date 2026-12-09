package com.seatlock.catalog;


import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
public class CatalogIntegrationTest {

    @Container
    @ServiceConnection
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-alpine");

//    @DynamicPropertySource
//    static void registerPostgresProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//    }


    @Autowired
    private MockMvc mockMvc;

    @Test
    void getEvent_whenExists_returnsEventDetail() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/events/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Spring Symphony 2026"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.venue").value("Tehran Vahdat Hall"));
    }

    @Test
    void getEvent_whenMissing_returns404WithProblemDetail() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/events/9999"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(404))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Event not found"));
    }

    @Test
    void getSeats_whenEventExists_returnsAllSeats() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/events/1/seats"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$", Matchers.hasSize(6)))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].seatNumber").exists());
    }

    @Test
    void getSeats_whenEventMissing_returns404() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/events/9999/seats"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}
