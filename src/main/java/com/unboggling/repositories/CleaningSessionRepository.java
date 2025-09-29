package com.unboggling.repositories;

import com.unboggling.model.CleaningSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CleaningSessionRepository extends JpaRepository<CleaningSession, Long> {

    @Query("SELECT c FROM CleaningSession c WHERE c.roomId = :roomId AND c.start < :end AND c.end > :start")
    List<CleaningSession> findOverlapping(@Param("roomId") Long roomId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}


