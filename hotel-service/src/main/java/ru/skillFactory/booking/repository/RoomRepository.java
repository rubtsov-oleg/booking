package ru.skillFactory.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.skillFactory.booking.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    @Query("""
              select r from Room r
              where r.available = true
                and r.id not in (
                   select b.room.id from RoomBooking b
                   where not (b.endDate <= :startDate or b.startDate >= :endDate)
                )
                and r.id not in (
                   select l.room.id from RoomLock l
                   where not (l.endDate <= :startDate or l.startDate >= :endDate)
                )
            """)
    List<Room> findAvailable(LocalDate startDate, LocalDate endDate);

    @Query("""
              select r from Room r
              where r.available = true
                and r.id not in (
                   select b.room.id from RoomBooking b
                   where not (b.endDate <= :startDate or b.startDate >= :endDate)
                )
                and r.id not in (
                   select l.room.id from RoomLock l
                   where not (l.endDate <= :startDate or l.startDate >= :endDate)
                )
              order by r.timesBooked asc, r.id asc
            """)
    List<Room> findRecommended(LocalDate startDate, LocalDate endDate);
}
