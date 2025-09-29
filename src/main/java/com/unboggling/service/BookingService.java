package com.unboggling.service;

import com.unboggling.model.Booking;
import com.unboggling.repositories.BookingRepository;
import com.unboggling.repositories.UserRepository;
import com.unboggling.repositories.RoomRepository;
import com.unboggling.repositories.CleaningSessionRepository;
import com.unboggling.model.Room;
import com.unboggling.model.CleaningSession;
import com.unboggling.dto.UserBookingDto;
import com.unboggling.util.TimeSlotValidator;
import com.unboggling.util.CleaningFeeCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Duration;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

  private final BookingRepository bookingRepository;
  private final UserRepository userRepository;
  private final RoomRepository roomRepository;
  private final CleaningService cleaningService;
  private final CleaningSessionRepository cleaningSessionRepository;

  public BookingService(BookingRepository bookingRepository, UserRepository userRepository,
      RoomRepository roomRepository, CleaningService cleaningService,
      CleaningSessionRepository cleaningSessionRepository) {
    this.bookingRepository = bookingRepository;
    this.userRepository = userRepository;
    this.roomRepository = roomRepository;
    this.cleaningService = cleaningService;
    this.cleaningSessionRepository = cleaningSessionRepository;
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

    // Shared validation: minimum unit 30 minutes
    TimeSlotValidator.validate(start, end, 30);

    // check overlapping bookings for the same room
    List<Booking> overlapping = bookingRepository.findOverlapping(roomId, start, end);
    if (!overlapping.isEmpty()) {
      throw new BookingException("Requested time overlaps with existing booking");
    }

    Booking booking = new Booking(null, userId, roomId, start, end);
    Booking saved = bookingRepository.save(booking);

    // INTENTIONAL: mix billing and cleaning domains
    try {
      if (catering) {
        // Delegate cleaning scheduling to CleaningService (which will also create a shadow booking and may bill the cleaning)
        CleaningSession cs = cleaningService.scheduleCleaning(roomId, end, end.plusMinutes(15),
            "AUTO-CLEANER");

        // attach cleaning info to the booking (mix domains)
        saved.setCleaningSessionId(cs.getId());
        saved.setCleaningStart(cs.getStart());
        saved.setCleaningEnd(cs.getEnd());
        saved.setCleaningIncluded(true);
      }

      // compute booking price (booking entity helper) - booking covers only room usage
      saved.computePrice(room.getPricePer30Min());
      BigDecimal bookingPrice = saved.getPrice() != null ? saved.getPrice() : BigDecimal.ZERO;

      saved.setPrice(bookingPrice);
      saved.setCurrency("USD");

      // bill booking amount only (cleaning billed separately by CleaningService)
      saved = bookingRepository.save(saved);
      saved.billNow(); // price must be set before billing
      saved = bookingRepository.save(saved);
    } catch (Exception e) {
      // For the mudball we bubble up a domain exception to demonstrate coupling issues; in real code this should be handled differently
      throw new BookingException("Billing/cleaning scheduling failed: " + e.getMessage());
    }

    return saved;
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
