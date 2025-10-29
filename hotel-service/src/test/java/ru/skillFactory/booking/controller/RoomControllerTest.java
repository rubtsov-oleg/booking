package ru.skillFactory.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.skillFactory.booking.dto.RoomDto;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Test
    void testCreateRoom_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        RoomDto room = new RoomDto();
        room.setNumber("101");
        room.setAvailable(true);

        mockMvc.perform(post("/api/rooms")
                        .param("hotelId", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUpdateRoom_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        RoomDto room = new RoomDto();
        room.setNumber("102");
        room.setAvailable(true);

        mockMvc.perform(put("/api/rooms/123e4567-e89b-12d3-a456-426614174000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testDeleteRoom_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/rooms/123e4567-e89b-12d3-a456-426614174000"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetAvailableRooms_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);

        mockMvc.perform(get("/api/rooms")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetRecommendedRooms_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);

        mockMvc.perform(get("/api/rooms/recommend")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isUnauthorized());
    }
}
