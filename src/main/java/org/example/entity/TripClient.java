package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
    @NotNull(message = "Ticket price cannot be null!")
    @DecimalMin(value = "2.00", inclusive = false,
            message = "Ticket price must be greater than 2.00!")
    @Digits(integer = 8, fraction = 2,
            message = "Ticket price must have at most 8 integer digits and 2 decimal places!")
    private BigDecimal ticketPrice;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tripId")
    @JoinColumn(name = "trip_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Trip cannot be null!")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("clientPersonId")
    @JoinColumn(name = "client_person_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Client cannot be null!")
    private Client client;
}