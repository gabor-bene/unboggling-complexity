package com.unboggling.service;

import com.unboggling.external.BillingClient;
import com.unboggling.model.Booking;
import com.unboggling.repositories.BookingRepository;
import org.springframework.stereotype.Service;

@Service
public class BillingService {

  private final BillingClient client;
  private final BookingRepository bookingRepository;

  public BillingService(BillingClient client, BookingRepository bookingRepository) {
    this.client = client;
    this.bookingRepository = bookingRepository;
  }

  public void createBillingForBooking(Long bookingId) {
    bookingRepository.findById(bookingId).ifPresent(booking -> {
      billNow(booking);
      bookingRepository.save(booking);
    });
  }

  private void billNow(Booking booking) {
    if (booking.getPrice() == null) {
      throw new IllegalStateException("Price must be set before billing");
    }
    String inv = client.createInvoice(booking);
    booking.setInvoiceId(inv);
    booking.setBillingStatus("PENDING");
  }

}
