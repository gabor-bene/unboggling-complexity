package com.unboggling.service;

import com.unboggling.model.Booking;
import com.unboggling.repositories.BookingRepository;
import com.unboggling.repositories.UserRepository;
import com.unboggling.repositories.RoomRepository;
import com.unboggling.model.User;
import com.unboggling.model.Room;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository, RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Booking createBooking(Long userId, Long roomId, LocalDateTime start, LocalDateTime end) {
        // validate user exists
        User user = userRepository.findById(userId).orElseThrow(() -> new BookingException("User not found: " + userId));
        // validate room exists
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new BookingException("Room not found: " + roomId));

        if (start == null || end == null) {
            throw new BookingException("Start and end must be provided");
        }
        if (!start.isBefore(end)) {
            throw new BookingException("Start must be before end");
        }

        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < 30) {
            throw new BookingException("Minimum booking duration is 30 minutes");
        }
        if (minutes % 30 != 0) {
            throw new BookingException("Booking duration must be a multiple of 30 minutes");
        }

        // only quarter starts allowed (0,15,30,45)
        int startMinute = start.getMinute();
        int endMinute = end.getMinute();
        if (startMinute % 15 != 0 || endMinute % 15 != 0) {
            throw new BookingException("Start and end times must be on 15-minute boundaries (quarters)");
        }

        // check overlapping bookings for the same room
        List<Booking> overlapping = bookingRepository.findOverlapping(roomId, start, end);
        if (!overlapping.isEmpty()) {
            throw new BookingException("Requested time overlaps with existing booking");
        }

        Booking booking = new Booking(null, userId, roomId, start, end);
        Booking saved = bookingRepository.save(booking);

        // INTENTIONAL: mix billing into the booking lifecycle by invoking entity-level billing
        try {
            saved.billNow(room.getPricePer30Min()); // booking.billNow() uses mudball BillingClient and sets invoiceId/billingStatus
            saved = bookingRepository.save(saved);
        } catch (Exception e) {
            // For the mudball we bubble up a domain exception to demonstrate coupling issues; in real code this should be handled differently
            throw new BookingException("Billing failed: " + e.getMessage());
        }

        return saved;
    }

    public List<Booking> listBookings() {
        return bookingRepository.findAll();
    }
}
