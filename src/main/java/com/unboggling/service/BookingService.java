package com.unboggling.service;

import com.unboggling.dto.UserBookingDto;
import com.unboggling.model.Booking;
import com.unboggling.model.CleaningSession;
import com.unboggling.model.Room;
import com.unboggling.repositories.BookingRepository;
import com.unboggling.repositories.CleaningSessionRepository;
import com.unboggling.repositories.RoomRepository;
import com.unboggling.repositories.UserRepository;
import com.unboggling.util.CleaningFeeCalculator;
import com.unboggling.util.TimeSlotValidator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unboggling.service.BillingService; // explicit import

@Service
public class BookingService {

  private final BookingRepository bookingRepository;
  private final UserRepository userRepository;
  private final RoomRepository roomRepository;
  private final CleaningService cleaningService;
  private final CleaningSessionRepository cleaningSessionRepository;
  private final BillingService billingService; // new

  public BookingService(BookingRepository bookingRepository, UserRepository userRepository,
      RoomRepository roomRepository, CleaningService cleaningService,
      CleaningSessionRepository cleaningSessionRepository, BillingService billingService) {
    this.bookingRepository = bookingRepository;
    this.userRepository = userRepository;
    this.roomRepository = roomRepository;
    this.cleaningService = cleaningService;
    this.cleaningSessionRepository = cleaningSessionRepository;
    this.billingService = billingService;
  }

  @Transactional
  public Booking createBooking(Long userId, Long roomId, LocalDateTime start, LocalDateTime end,
      boolean catering) {
    // validate user exists (no local variable to avoid unused warnings)
    userRepository.findById(userId)
        .orElseThrow(() -> new BookingException("User not found: " + userId));
    // validate room exists
    Room room = roomRepository.findById(roomId)
        .orElseThrow(() -> new BookingException("Room not found: " + roomId));

    TimeSlotValidator.validate(start, end, 30);

    // check overlapping bookings for the same room
    List<Booking> overlapping = bookingRepository.findOverlapping(roomId, start, end);
    if (!overlapping.isEmpty()) {
      throw new BookingException("Requested time overlaps with existing booking");
    }

    Booking booking = new Booking(null, userId, roomId, start, end);
    Booking saved = bookingRepository.save(booking);

    // schedule cleaning if requested (cleaningService will handle its own billing using BillingService)
    if (catering) {
      CleaningSession cs = cleaningService.scheduleCleaning(roomId, end, end.plusMinutes(15),
          "AUTO-CLEANER");

      // attach cleaning info to the booking (mix domains)
      saved.setCleaningSessionId(cs.getId());
      saved.setCleaningIncluded(true);
      saved = bookingRepository.save(saved);
    }

    // compute booking price (booking entity helper) - booking covers only room usage
    saved.computePrice(room.getPricePer30Min());
    BigDecimal bookingPrice = saved.getPrice() != null ? saved.getPrice() : BigDecimal.ZERO;

    saved.setPrice(bookingPrice);
    saved.setCurrency("USD");
    saved = bookingRepository.save(saved);

    // Attempt billing in a separate transaction so booking stays persisted even on billing failure
    try {
      boolean billed = billingService.billBooking(saved.getId());
      if (!billed) {
        // billing failed quickly; we still keep the booking but mark billing status accordingly (billingService does it)
        System.out.println("[BookingService] Billing attempt failed for booking " + saved.getId());
      }
    } catch (Exception e) {
      // Shouldn't happen because BillingService handles exceptions, but guard anyway
      System.out.println("[BookingService] Unexpected billing error: " + e.getMessage());
    }

    return bookingRepository.findById(saved.getId()).orElse(saved);
  }

  public List<Booking> listBookings() {
    return bookingRepository.findAll();
  }

  // New: list bookings for a user, include cleaning price when cleaningIncluded==true
  public List<UserBookingDto> listBookingsForUser(Long userId) {
    // validate user exists
    userRepository.findById(userId)
        .orElseThrow(() -> new BookingException("User not found: " + userId));

    List<Booking> bookings = bookingRepository.findByUserId(userId);
    List<UserBookingDto> out = new ArrayList<>();

    for (Booking b : bookings) {
      UserBookingDto dto = new UserBookingDto();
      dto.setBookingId(b.getId());
      dto.setRoomId(b.getRoomId());
      dto.setStart(b.getStart());
      dto.setEnd(b.getEnd());

      Optional<Room> r = roomRepository.findById(b.getRoomId());
      String roomName = r.map(Room::getName).orElse("Unknown");
      dto.setRoomName(roomName);

      dto.setBookingPrice(b.getPrice());

      boolean cleaningIncluded = Boolean.TRUE.equals(b.getCleaningIncluded());
      dto.setCleaningIncluded(cleaningIncluded);

      BigDecimal cleaningPrice = BigDecimal.ZERO;
      String cleaningInvoiceId = null;
      if (cleaningIncluded) {
        // prefer cleaning session stored price if available
        if (b.getCleaningSessionId() != null) {
          Optional<CleaningSession> csOpt = cleaningSessionRepository.findById(
              b.getCleaningSessionId());
          if (csOpt.isPresent()) {
            CleaningSession cs = csOpt.get();
            if (cs.getPrice() != null) {
              cleaningPrice = cs.getPrice();
            } else {
              // compute from size (new requirement: cleaning fee only depends on room size)
              if (r.isPresent()) {
                cleaningPrice = CleaningFeeCalculator.calculate(r.get().getSize());
              }
            }
            cleaningInvoiceId = cs.getInvoiceId();
          } else {
            // fallback: compute based on room size only
            if (r.isPresent()) {
              cleaningPrice = CleaningFeeCalculator.calculate(r.get().getSize());
            }
          }
        } else {
          // no cleaning session id recorded — compute based on room size only
          if (r.isPresent()) {
            cleaningPrice = CleaningFeeCalculator.calculate(r.get().getSize());
          }
        }
      }
      dto.setCleaningPrice(cleaningPrice);

      dto.setTotalPrice(b.getPrice().add(cleaningPrice != null ? cleaningPrice : BigDecimal.ZERO));
      dto.setCurrency(b.getCurrency() != null ? b.getCurrency() : "USD");

      dto.setBookingInvoiceId(b.getInvoiceId());
      dto.setCleaningInvoiceId(
          cleaningInvoiceId != null ? cleaningInvoiceId : b.getCleaningInvoiceId());

      out.add(dto);
    }

    return out;
  }
}
