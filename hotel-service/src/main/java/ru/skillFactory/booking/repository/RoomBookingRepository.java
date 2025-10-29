package ru.skillFactory.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.skillFactory.booking.model.RoomBooking;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomBookingRepository extends JpaRepository<RoomBooking, UUID> {
    Optional<RoomBooking> findByRequestId(String requestId);
}
