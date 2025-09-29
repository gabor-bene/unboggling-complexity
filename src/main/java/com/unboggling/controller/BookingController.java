package com.unboggling.controller;

import com.unboggling.dto.BookingRequest;
import com.unboggling.model.Booking;
import com.unboggling.service.BookingException;
import com.unboggling.service.BookingService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

  private final BookingService bookingService;

  @Autowired
  public BookingController(BookingService bookingService) {
    this.bookingService = bookingService;
  }

  @GetMapping
  public List<Booking> getBookings() {
    return bookingService.listBookings();
  }

  @PostMapping
  public Booking createBooking(@RequestBody BookingRequest request) {
    return bookingService.createBooking(request.getUserId(), request.getRoomId(),
        request.getStart(), request.getEnd(), request.isCatering());
  }

  @ExceptionHandler(BookingException.class)
  public ResponseEntity<String> handleBookingException(BookingException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
  }
}
