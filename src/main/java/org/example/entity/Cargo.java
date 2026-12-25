package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cargo")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Cargo extends BaseEntity {
    @Column(name = "description", nullable = false, length = 200)
    private String description;

    @Column(name = "weight", nullable = false, precision = 10, scale = 2)
    private BigDecimal weight;

    @Column(name = "price_for_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal priceForKg;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    @ToString.Exclude
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_person_id", nullable = false)
    @ToString.Exclude
    private Client client;
}