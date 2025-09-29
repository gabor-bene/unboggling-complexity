package com.unboggling.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.unboggling.mudball.BillingClient;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime start;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime end;

    // Billing-related fields (intentional domain mixing)
    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "currency")
    private String currency;

    @Column(name = "invoice_id")
    private String invoiceId;

    @Column(name = "billing_status")
    private String billingStatus;

    // INTENTIONAL: mixing cleaning domain into booking entity
    @Column(name = "cleaning_session_id")
    private Long cleaningSessionId;

    @Column(name = "cleaning_start")
    private LocalDateTime cleaningStart;

    @Column(name = "cleaning_end")
    private LocalDateTime cleaningEnd;

    @Column(name = "cleaning_included")
    private Boolean cleaningIncluded;

    // cleaning billing fields (mixed)
    @Column(name = "cleaning_invoice_id")
    private String cleaningInvoiceId;

    @Column(name = "cleaning_billing_status")
    private String cleaningBillingStatus;

    // ORM-level coupling: reference to the CleaningSession entity (many bookings might reference a cleaning session in this muddy model)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cleaning_session_id", insertable = false, updatable = false)
    private CleaningSession cleaningSession;

    public Booking() {}

    public Booking(Long id, Long userId, Long roomId, LocalDateTime start, LocalDateTime end) {
        this.id = id;
        this.userId = userId;
        this.roomId = roomId;
        this.start = start;
        this.end = end;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }

    public LocalDateTime getEnd() { return end; }
    public void setEnd(LocalDateTime end) { this.end = end; }

    // Billing getters/setters
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }

    public String getBillingStatus() { return billingStatus; }
    public void setBillingStatus(String billingStatus) { this.billingStatus = billingStatus; }

    // Cleaning-related getters/setters (mixed domain)
    public Long getCleaningSessionId() { return cleaningSessionId; }
    public void setCleaningSessionId(Long cleaningSessionId) { this.cleaningSessionId = cleaningSessionId; }

    public LocalDateTime getCleaningStart() { return cleaningStart; }
    public void setCleaningStart(LocalDateTime cleaningStart) { this.cleaningStart = cleaningStart; }

    public LocalDateTime getCleaningEnd() { return cleaningEnd; }
    public void setCleaningEnd(LocalDateTime cleaningEnd) { this.cleaningEnd = cleaningEnd; }

    public Boolean getCleaningIncluded() { return cleaningIncluded; }
    public void setCleaningIncluded(Boolean cleaningIncluded) { this.cleaningIncluded = cleaningIncluded; }

    public String getCleaningInvoiceId() { return cleaningInvoiceId; }
    public void setCleaningInvoiceId(String cleaningInvoiceId) { this.cleaningInvoiceId = cleaningInvoiceId; }

    public String getCleaningBillingStatus() { return cleaningBillingStatus; }
    public void setCleaningBillingStatus(String cleaningBillingStatus) { this.cleaningBillingStatus = cleaningBillingStatus; }

    public CleaningSession getCleaningSession() { return cleaningSession; }
    public void setCleaningSession(CleaningSession cleaningSession) { this.cleaningSession = cleaningSession; }

    // Intentionally mixed-in billing logic: compute a simple price and call a BillingClient
    public void computePrice(BigDecimal roomPricePer30Min) {
        if (start == null || end == null) return;
        if (roomPricePer30Min == null) {
            throw new IllegalArgumentException("Room price is required for billing.");
        }
        long minutes = java.time.Duration.between(start, end).toMinutes();
        long unitsCount = minutes / 30; // integer units; booking service enforces minutes % 30 == 0
        this.price = roomPricePer30Min.multiply(BigDecimal.valueOf(unitsCount));
        this.currency = "USD";
    }

    // Synchronously create an invoice via a mudball BillingClient (mixing concerns)
    public void billNow() {
        if (this.price == null) {
            throw new IllegalStateException("Price must be set before billing");
        }
        BillingClient client = new BillingClient(); // intentional 'new' to couple billing
        String inv = client.createInvoice(this);
        this.invoiceId = inv;
        this.billingStatus = "PENDING"; // for demo purposes assume immediate success
    }
}
