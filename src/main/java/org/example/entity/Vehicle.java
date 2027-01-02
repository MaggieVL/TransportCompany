package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.validator.ValidVehicleCapacity;
import org.example.validator.VehicleCapacity;
import java.util.HashSet;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(
        name = "vehicle",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_vehicle_vehicle_number",
                        columnNames = "vehicle_number"
                )
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@ValidVehicleCapacity
public class Vehicle extends BaseEntity implements VehicleCapacity {

    @Column(name = "vehicle_number", nullable = false, length = 10)
    @NotBlank(message = "Vehicle number cannot be blank!")
    @Size(max = 10, message = "Vehicle number must not exceed 10 characters!")
    @Pattern(regexp = "^[A-Z0-9]+$",
            message = "Vehicle number must contain only uppercase Latin letters and digits!")
    private String vehicleNumber;

    @Column(name = "load_capacity", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Load capacity cannot be null!")
    @DecimalMin(value = "0.00", message = "Load capacity cannot be negative!")
    @Digits(integer = 8, fraction = 2,
            message = "Load capacity must have up to 8 integer and 2 decimal digits!")
    private BigDecimal loadCapacity;

    @Column(name = "passenger_capacity", nullable = false)
    @NotNull(message = "Passenger capacity cannot be null!")
    @PositiveOrZero(message = "Passenger capacity cannot be negative!")
    private Integer passengerCapacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_type_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Vehicle type cannot be null!")
    private VehicleType vehicleType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transport_company_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Transport company cannot be null!")
    private TransportCompany transportCompany;

    @OneToMany(mappedBy = "vehicle")
    @ToString.Exclude
    private Set<Trip> trips = new HashSet<>();
}