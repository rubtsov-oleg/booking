package ru.skillFactory.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.skillFactory.booking.config.TestConfig;
import ru.skillFactory.booking.dto.booking.BookingRequestDto;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.sql.init.mode=never",
        "spring.sql.init.data-locations=",
        "spring.sql.init.schema-locations=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestConfig.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateBooking_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        BookingRequestDto request = new BookingRequestDto();
        request.setRoomId(UUID.randomUUID());
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(3));

        mockMvc.perform(post("/booking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetUserBookings_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/bookings"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetBookingById_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        UUID bookingId = UUID.randomUUID();
        mockMvc.perform(get("/booking/" + bookingId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCancelBooking_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        UUID bookingId = UUID.randomUUID();
        mockMvc.perform(delete("/booking/" + bookingId))
                .andExpect(status().isUnauthorized());
    }
}
