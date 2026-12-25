package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
    @NotBlank(message = "Cargo description cannot be blank!")
    @Size(max = 200, message = "Cargo description must not exceed 200 characters!")
    private String description;

    @Column(name = "weight", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Cargo weight cannot be null!")
    @DecimalMin(value = "0.00", inclusive = false,
            message = "Cargo weight must be greater than zero!")
    @Digits(integer = 8, fraction = 2,
            message = "Cargo weight must have at most 8 integer digits and 2 decimal places!")
    private BigDecimal weight;

    @Column(name = "price_per_kg", nullable = false, precision = 5, scale = 2)
    @NotNull(message = "Price per kilogram cannot be null!")
    @DecimalMin(value = "0.00", inclusive = false,
            message = "Price per kilogram must be greater than zero!")
    @Digits(integer = 3, fraction = 2,
            message = "Price per kilogram must have at most 3 integer digits and 2 decimal places!")
    private BigDecimal pricePerKg;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Trip cannot be null!")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_person_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Client cannot be null!")
    private Client client;
}