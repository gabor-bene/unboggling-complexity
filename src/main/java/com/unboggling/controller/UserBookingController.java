package com.unboggling.controller;

import com.unboggling.dto.UserBookingDto;
import com.unboggling.service.BookingException;
import com.unboggling.service.BookingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

