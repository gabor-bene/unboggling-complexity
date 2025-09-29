package com.unboggling.repositories;

import com.unboggling.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.roomId = :roomId AND b.start < :end AND b.end > :start")
    List<Booking> findOverlapping(@Param("roomId") Long roomId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // find bookings for a specific room
    List<Booking> findByRoomId(Long roomId);

    // find bookings for a specific user
    List<Booking> findByUserId(Long userId);
}
