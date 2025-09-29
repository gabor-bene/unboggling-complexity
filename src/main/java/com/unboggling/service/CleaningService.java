package com.unboggling.service;

import com.unboggling.model.Booking;
import com.unboggling.model.CleaningSession;
import com.unboggling.model.Room;
import com.unboggling.repositories.BookingRepository;
import com.unboggling.repositories.CleaningSessionRepository;
import com.unboggling.repositories.RoomRepository;
import com.unboggling.util.CleaningFeeCalculator;
import com.unboggling.util.TimeSlotValidator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CleaningService {
    private final CleaningSessionRepository cleaningSessionRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public CleaningService(CleaningSessionRepository cleaningSessionRepository, BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.cleaningSessionRepository = cleaningSessionRepository;
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public CleaningSession scheduleCleaning(Long roomId, LocalDateTime start, LocalDateTime end, String cleaner) {
        // Shared validation: minimum unit 15 minutes
        TimeSlotValidator.validate(start, end, 15);

        // prevent scheduling cleaning that overlaps existing cleaning
        List<CleaningSession> overlappingCleaning = cleaningSessionRepository.findOverlapping(roomId, start, end);
        if (!overlappingCleaning.isEmpty()) {
            throw new BookingException("Requested cleaning time overlaps with existing cleaning session");
        }

        // prevent scheduling cleaning during an existing booking
        var overlappingBookings = bookingRepository.findOverlapping(roomId, start, end);
        if (!overlappingBookings.isEmpty()) {
            throw new BookingException("Requested cleaning time overlaps with an existing booking");
        }

        CleaningSession session = new CleaningSession(null, roomId, start, end, cleaner);
        CleaningSession saved = cleaningSessionRepository.save(session);

        // Compute cleaning fee based on room size and duration
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new BookingException("Room not found for cleaning billing: " + roomId));
        BigDecimal cleaningFee = CleaningFeeCalculator.calculate(room.getSize());

        saved.setPrice(cleaningFee);
        saved.setCurrency("USD");
        cleaningSessionRepository.save(saved);

        // INTENTIONAL: Mix domains — create a shadow booking entry to mark the room as blocked in the bookings table.
        Booking shadow = new Booking();
        shadow.setId(null);
        shadow.setUserId(0L); // sentinel user (not a real user)
        shadow.setRoomId(roomId);
        shadow.setStart(start);
        shadow.setEnd(end);
        shadow.setCleaningIncluded(false); // avoid recursive cleaning billing in Booking.billNow
        shadow.setCleaningSessionId(saved.getId());
        shadow.setCleaningStart(start);
        shadow.setCleaningEnd(end);

        // attach cleaning billing info to the shadow booking as the amount to bill
        shadow.setPrice(cleaningFee);
        shadow.setCurrency("USD");

        Booking savedShadow = bookingRepository.save(shadow);

        // INTENTIONAL: Bill cleaning by re-using booking billing flow (booking.billNow), increasing coupling/frailty
        try {
            // booking.billNow() expects price already set on the entity; call no-arg billNow()
            savedShadow.billNow();
            savedShadow = bookingRepository.save(savedShadow);

            // copy invoice info back to cleaning session
            saved.setInvoiceId(savedShadow.getInvoiceId());
            saved.setBillingStatus(savedShadow.getBillingStatus());
            cleaningSessionRepository.save(saved);

            // also copy invoice info to the shadow booking cleaning fields for visibility
            savedShadow.setCleaningInvoiceId(savedShadow.getInvoiceId());
            savedShadow.setCleaningBillingStatus(savedShadow.getBillingStatus());
            bookingRepository.save(savedShadow);
        } catch (Exception e) {
            // Billing failed via booking path — bubble up to demonstrate brittleness
            throw new BookingException("Cleaning billing failed via booking billing path: " + e.getMessage());
        }

        return saved;
    }

    public List<CleaningSession> listSessions() {
        return cleaningSessionRepository.findAll();
    }
}
