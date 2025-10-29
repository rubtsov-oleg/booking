package ru.skillFactory.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skillFactory.booking.model.Hotel;

import java.util.UUID;

public interface HotelRepository extends JpaRepository<Hotel, UUID> {
}
