package com.unboggling.service;

import com.unboggling.external.BillingClient;
import com.unboggling.model.Booking;
import com.unboggling.repositories.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingService {

  private final BookingRepository bookingRepository;
  private final BillingClient billingClient;

  public BillingService(BookingRepository bookingRepository) {
    this.bookingRepository = bookingRepository;
    this.billingClient = new BillingClient();
  }

  /**
   * Bills a booking in a separate transaction. Returns true if invoice was created, false otherwise.
   * Tries a small number of immediate retries with short backoff so invoice creation is attempted ASAP.
   * Any exceptions from the external client are caught and billing status is persisted as FAILED.
   */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public boolean billBooking(Long bookingId) {
    Booking booking = bookingRepository.findById(bookingId).orElse(null);
    if (booking == null) {
      return false;
    }

    if (booking.getPrice() == null) {
      booking.setBillingStatus("FAILED: no price");
      bookingRepository.save(booking);
      return false;
    }

    final int maxAttempts = 3;
    final long backoffMs = 500L;
    Exception lastEx = null;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        String invoiceId = billingClient.createInvoice(booking);
        booking.setInvoiceId(invoiceId);
        booking.setBillingStatus("PAID");
        bookingRepository.save(booking);
        return true;
      } catch (RuntimeException e) {
        lastEx = e;
        // Log and maybe retry
        System.out.println("[BillingService] attempt " + attempt + " failed: " + e.getMessage());
        if (attempt < maxAttempts) {
          try {
            Thread.sleep(backoffMs);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            break;
          }
        }
      }
    }

    // all attempts failed -> persist failed status with last error message
    String msg = lastEx != null ? lastEx.getMessage() : "unknown";
    booking.setBillingStatus("FAILED: " + msg);
    bookingRepository.save(booking);
    return false;
  }
}
