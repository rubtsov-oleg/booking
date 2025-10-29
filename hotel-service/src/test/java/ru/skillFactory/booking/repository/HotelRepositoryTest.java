package ru.skillFactory.booking.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import ru.skillFactory.booking.model.Hotel;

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
class HotelRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private HotelRepository hotelRepository;

    private Hotel testHotel;

    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
                .name("Test Hotel")
                .address("Test Address")
                .build();
        testHotel = entityManager.persistAndFlush(testHotel);
    }

    @Test
    void testFindById() {
        Optional<Hotel> hotel = hotelRepository.findById(testHotel.getId());

        assertTrue(hotel.isPresent());
        assertEquals(testHotel.getName(), hotel.get().getName());
        assertEquals(testHotel.getAddress(), hotel.get().getAddress());
    }

    @Test
    void testFindById_NotFound() {
        Optional<Hotel> hotel = hotelRepository.findById(UUID.randomUUID());

        assertFalse(hotel.isPresent());
    }

    @Test
    void testFindAll() {
        List<Hotel> hotels = hotelRepository.findAll();

        assertNotNull(hotels);
        assertEquals(1, hotels.size());
        assertEquals(testHotel.getName(), hotels.get(0).getName());
    }

    @Test
    void testSave() {
        Hotel newHotel = Hotel.builder()
                .name("New Hotel")
                .address("New Address")
                .build();

        Hotel savedHotel = hotelRepository.save(newHotel);

        assertNotNull(savedHotel.getId());
        assertEquals(newHotel.getName(), savedHotel.getName());
        assertEquals(newHotel.getAddress(), savedHotel.getAddress());
    }

    @Test
    void testDeleteById() {
        hotelRepository.deleteById(testHotel.getId());

        Optional<Hotel> hotel = hotelRepository.findById(testHotel.getId());
        assertFalse(hotel.isPresent());
    }
}
