package com.seatlock.booking;

import com.seatlock.booking.dto.ReserveBookingRequest;
import com.seatlock.booking.exception.SeatAlreadyBookedException;
import com.seatlock.booking.service.BookingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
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
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class BookingIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-alpine");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:8.10-alpine")
            .withExposedPorts(6379);
    @Autowired
    MockMvc mockMvc;
    @Autowired
    BookingService bookingService;

    @DynamicPropertySource
    static void redisProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Test
    void reserve_success_returns201() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventId":1,"seatId":100,"userId":"u1","idempotencyKey":"k-100"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.seatId").value(100));
    }

    @Test
    void reserve_duplicateSeat_returns409() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventId":1,"seatId":200,"userId":"a","idempotencyKey":"k-200-a"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventId":1,"seatId":200,"userId":"b","idempotencyKey":"k-200-b"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Seat already booked"));
    }

    @Test
    void reserve_idempotentReplay_returns200() throws Exception {
        String body = """
                {"eventId":1,"seatId":300,"userId":"u","idempotencyKey":"k-300"}
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(MockMvcResultMatchers.status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.seatId").value(300));
    }

    @Test
    void concurrentReservation_exactlyOneWins() throws Exception {
        int attempts = 10;
        Long eventId = 1L;
        Long seatId = 999L;

        ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();
        CyclicBarrier barrier = new CyclicBarrier(attempts);

        List<Future<Boolean>> results = new ArrayList<>();

        for (int i = 0; i < attempts; i++) {
            final int idx = i;
            results.add(pool.submit(() -> {
                barrier.await();
                try {
                    bookingService.reserve(new ReserveBookingRequest(
                            eventId, seatId, "user" + idx, "key-" + idx));
                    return true;
                } catch (SeatAlreadyBookedException e) {
                    return false;
                }
            }));
        }

        long successes = 0;
        for (Future<Boolean> f : results) {
            if (f.get(10, TimeUnit.SECONDS)) successes++;
        }
        pool.shutdown();

        Assertions.assertEquals(1, successes, "Exactly one reservation should succeed");
    }
}
