package com.unboggling.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    // Price tag for the room (for billing purposes)
    @Column(name = "price_per_30min", nullable = false)
    private BigDecimal pricePer30Min;

    public Room() {}

    public Room(Long id, String name, BigDecimal pricePer30Min) {
        this.id = id;
        this.name = name;
        this.pricePer30Min = pricePer30Min;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPricePer30Min() { return pricePer30Min; }
    public void setPricePer30Min(BigDecimal pricePer30Min) { this.pricePer30Min = pricePer30Min; }
}
