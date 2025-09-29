package com.unboggling.controller;

import com.unboggling.dto.UserBookingDto;
import com.unboggling.service.BookingService;
import com.unboggling.service.BookingException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserBookingController {
    private final BookingService bookingService;

    public UserBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/{userId}/bookings")
    public ResponseEntity<List<UserBookingDto>> getUserBookings(@PathVariable Long userId) {
        List<UserBookingDto> dtos = bookingService.listBookingsForUser(userId);
        return ResponseEntity.ok(dtos);
    }

    @ExceptionHandler(BookingException.class)
    public ResponseEntity<String> handleBookingException(BookingException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}

