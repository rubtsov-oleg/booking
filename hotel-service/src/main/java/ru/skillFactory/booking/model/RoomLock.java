package ru.skillFactory.booking.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "room_locks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomLock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "request_id", unique = true, nullable = false)
    private String requestId;

    @Column(name = "booking_id", nullable = false)
    private UUID bookingId;

    @Column(name = "applied_to_stats", nullable = false)
    private boolean appliedToStats;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
