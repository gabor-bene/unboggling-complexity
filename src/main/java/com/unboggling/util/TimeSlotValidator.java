package com.unboggling.util;

import com.unboggling.service.BookingException;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Shared time-slot validation utilities used by both booking and cleaning domains.
 */
public final class TimeSlotValidator {
    private TimeSlotValidator() {}

    public static void validate(LocalDateTime start, LocalDateTime end, int minMinutes) {
        if (start == null || end == null) {
            throw new BookingException("Start and end must be provided");
        }
        if (!start.isBefore(end)) {
            throw new BookingException("Start must be before end");
        }

        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < minMinutes) {
            throw new BookingException("Minimum duration is " + minMinutes + " minutes");
        }
        if (minutes % minMinutes != 0) {
            throw new BookingException("Duration must be a multiple of " + minMinutes + " minutes");
        }

        // enforce quarter boundaries for both start and end
        int startMinute = start.getMinute();
        int endMinute = end.getMinute();
        if (startMinute % 15 != 0 || endMinute % 15 != 0) {
            throw new BookingException("Start and end times must be on 15-minute boundaries (quarters)");
        }
    }
}

