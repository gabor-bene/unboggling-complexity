package com.unboggling.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cleaning_sessions")
public class CleaningSession {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "room_id", nullable = false)
  private Long roomId;

  @Column(name = "start_time", nullable = false)
  private LocalDateTime start;

  @Column(name = "end_time", nullable = false)
  private LocalDateTime end;

  @Column(name = "cleaner")
  private String cleaner;

  // Billing fields (mixing domains)
  @Column(name = "price")
  private BigDecimal price;

  @Column(name = "currency")
  private String currency;

  @Column(name = "invoice_id")
  private String invoiceId;

  @Column(name = "billing_status")
  private String billingStatus;

  public CleaningSession() {
  }

  public CleaningSession(Long id, Long roomId, LocalDateTime start, LocalDateTime end,
      String cleaner) {
    this.id = id;
    this.roomId = roomId;
    this.start = start;
    this.end = end;
    this.cleaner = cleaner;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getRoomId() {
    return roomId;
  }

  public void setRoomId(Long roomId) {
    this.roomId = roomId;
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

  public String getCleaner() {
    return cleaner;
  }

  public void setCleaner(String cleaner) {
    this.cleaner = cleaner;
  }

  // Billing getters/setters
  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public String getInvoiceId() {
    return invoiceId;
  }

  public void setInvoiceId(String invoiceId) {
    this.invoiceId = invoiceId;
  }

  public String getBillingStatus() {
    return billingStatus;
  }

  public void setBillingStatus(String billingStatus) {
    this.billingStatus = billingStatus;
  }
}
