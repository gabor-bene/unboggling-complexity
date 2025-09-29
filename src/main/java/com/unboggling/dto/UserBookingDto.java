package com.unboggling.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UserBookingDto {

  private Long bookingId;
  private Long roomId;
  private String roomName;

  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  private LocalDateTime start;
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  private LocalDateTime end;

  private BigDecimal bookingPrice;
  private boolean cleaningIncluded;
  private BigDecimal cleaningPrice;
  private BigDecimal totalPrice;
  private String currency;

  private String bookingInvoiceId;
  private String cleaningInvoiceId;

  public UserBookingDto() {
  }

  // getters & setters
  public Long getBookingId() {
    return bookingId;
  }

  public void setBookingId(Long bookingId) {
    this.bookingId = bookingId;
  }

  public Long getRoomId() {
    return roomId;
  }

  public void setRoomId(Long roomId) {
    this.roomId = roomId;
  }

  public String getRoomName() {
    return roomName;
  }

  public void setRoomName(String roomName) {
    this.roomName = roomName;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public void setStart(LocalDateTime start) {
    this.start = start;
  }

  public LocalDateTime getEnd() {
    return end;
  }

  public void setEnd(LocalDateTime end) {
    this.end = end;
  }

  public BigDecimal getBookingPrice() {
    return bookingPrice;
  }

  public void setBookingPrice(BigDecimal bookingPrice) {
    this.bookingPrice = bookingPrice;
  }

  public boolean isCleaningIncluded() {
    return cleaningIncluded;
  }

  public void setCleaningIncluded(boolean cleaningIncluded) {
    this.cleaningIncluded = cleaningIncluded;
  }

  public BigDecimal getCleaningPrice() {
    return cleaningPrice;
  }

  public void setCleaningPrice(BigDecimal cleaningPrice) {
    this.cleaningPrice = cleaningPrice;
  }

  public BigDecimal getTotalPrice() {
    return totalPrice;
  }

  public void setTotalPrice(BigDecimal totalPrice) {
    this.totalPrice = totalPrice;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public String getBookingInvoiceId() {
    return bookingInvoiceId;
  }

  public void setBookingInvoiceId(String bookingInvoiceId) {
    this.bookingInvoiceId = bookingInvoiceId;
  }

  public String getCleaningInvoiceId() {
    return cleaningInvoiceId;
  }

  public void setCleaningInvoiceId(String cleaningInvoiceId) {
    this.cleaningInvoiceId = cleaningInvoiceId;
  }
}

