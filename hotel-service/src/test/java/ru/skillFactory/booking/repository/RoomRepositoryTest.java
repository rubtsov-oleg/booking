package ru.skillFactory.booking.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import ru.skillFactory.booking.model.Hotel;
import ru.skillFactory.booking.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.sql.init.mode=never",
        "spring.sql.init.data-locations="
})
class RoomRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private HotelRepository hotelRepository;

    private Hotel testHotel;
    private Room testRoom;

    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
                .name("Test Hotel")
                .address("Test Address")
                .build();
        testHotel = entityManager.persistAndFlush(testHotel);

        testRoom = Room.builder()
                .hotel(testHotel)
                .number("101")
                .available(true)
                .timesBooked(0)
                .version(0L)
                .build();
        testRoom = entityManager.persistAndFlush(testRoom);
    }

    @Test
    void testFindById() {
        Optional<Room> room = roomRepository.findById(testRoom.getId());

        assertTrue(room.isPresent());
        assertEquals(testRoom.getNumber(), room.get().getNumber());
        assertEquals(testRoom.isAvailable(), room.get().isAvailable());
    }

    @Test
    void testFindById_NotFound() {
        Optional<Room> room = roomRepository.findById(UUID.randomUUID());

        assertFalse(room.isPresent());
    }

    @Test
    void testFindAll() {
        List<Room> rooms = roomRepository.findAll();

        assertNotNull(rooms);
        assertEquals(1, rooms.size());
        assertEquals(testRoom.getNumber(), rooms.get(0).getNumber());
    }

    @Test
    void testSave() {
        Room newRoom = Room.builder()
                .hotel(testHotel)
                .number("102")
                .available(true)
                .timesBooked(0)
                .build();

        Room savedRoom = roomRepository.save(newRoom);

        assertNotNull(savedRoom.getId());
        assertEquals(newRoom.getNumber(), savedRoom.getNumber());
        assertEquals(newRoom.isAvailable(), savedRoom.isAvailable());
    }

    @Test
    void testDeleteById() {
        roomRepository.deleteById(testRoom.getId());

        Optional<Room> room = roomRepository.findById(testRoom.getId());
        assertFalse(room.isPresent());
    }

    @Test
    void testFindAvailable() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);

        List<Room> availableRooms = roomRepository.findAvailable(startDate, endDate);

        assertNotNull(availableRooms);
        assertEquals(1, availableRooms.size());
        assertEquals(testRoom.getId(), availableRooms.get(0).getId());
    }

    @Test
    void testFindRecommended() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);

        List<Room> recommendedRooms = roomRepository.findRecommended(startDate, endDate);

        assertNotNull(recommendedRooms);
        assertEquals(1, recommendedRooms.size());
        assertEquals(testRoom.getId(), recommendedRooms.get(0).getId());
    }
}
