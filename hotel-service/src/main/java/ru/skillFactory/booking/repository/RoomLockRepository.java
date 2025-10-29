package ru.skillFactory.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skillFactory.booking.model.RoomLock;

import java.util.Optional;
import java.util.UUID;

public interface RoomLockRepository extends JpaRepository<RoomLock, UUID> {
    Optional<RoomLock> findByRequestId(String requestId);
}
