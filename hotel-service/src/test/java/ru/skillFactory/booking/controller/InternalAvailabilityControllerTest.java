package ru.skillFactory.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.skillFactory.booking.service.AvailabilityService;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InternalAvailabilityController.class)
@AutoConfigureMockMvc(addFilters = false)
class InternalAvailabilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AvailabilityService availabilityService;

    @Test
    void confirmAvailability_shouldCallService_andReturnOk() throws Exception {
        UUID roomId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        UUID bookingId = UUID.randomUUID();
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = start.plusDays(3);

        String body = """
                {
                  "startDate":"%s",
                  "endDate":"%s",
                  "requestId":"%s",
                  "bookingId":"%s"
                }
                """.formatted(start, end, requestId, bookingId);

        mockMvc.perform(post("/api/rooms/{id}/confirm-availability", roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        Mockito.verify(availabilityService).confirmAvailability(
                eq(roomId), eq(start), eq(end), eq(requestId.toString()), eq(bookingId)
        );
    }

    @Test
    void release_shouldCallService_andReturnOk() throws Exception {
        UUID roomId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();

        String body = """
                { "requestId":"%s" }
                """.formatted(requestId);

        mockMvc.perform(post("/api/rooms/{id}/release", roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        Mockito.verify(availabilityService).release(eq(roomId), eq(requestId.toString()));
    }

    @Test
    void confirmAvailability_withoutBody_shouldReturnBadRequest() throws Exception {
        UUID roomId = UUID.randomUUID();

        mockMvc.perform(post("/api/rooms/{id}/confirm-availability", roomId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void release_withoutBody_shouldReturnBadRequest() throws Exception {
        UUID roomId = UUID.randomUUID();

        mockMvc.perform(post("/api/rooms/{id}/release", roomId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
