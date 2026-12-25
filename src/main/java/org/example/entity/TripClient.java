package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "trip_has_client")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class TripClient {

    @EmbeddedId
    private TripClientId id = new TripClientId();

    @Column(name = "ticket_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tripId")
    @JoinColumn(name = "trip_id", nullable = false)
    @ToString.Exclude
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("clientPersonId")
    @JoinColumn(name = "client_person_id", nullable = false)
    @ToString.Exclude
    private Client client;
}