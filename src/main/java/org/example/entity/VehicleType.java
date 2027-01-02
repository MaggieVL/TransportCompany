package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "vehicle_type",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_vehicle_type_name",
                        columnNames = "name"
                )
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class VehicleType extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank(message = "Vehicle type name cannot be blank!")
    @Size(max = 100, message = "Vehicle type name must not exceed 100 characters!")
    private String name;

    @Column(name = "max_load_capacity", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Maximum load capacity cannot be null!")
    @DecimalMin(value = "0.00", message = "Maximum load capacity cannot be negative!")
    @Digits(integer = 8, fraction = 2,
            message = "Maximum load capacity must have up to 8 integer and 2 decimal digits!")
    private BigDecimal maxLoadCapacity;

    @Column(name = "max_passenger_capacity", nullable = false)
    @NotNull(message = "Maximum passenger capacity cannot be null!")
    @PositiveOrZero(message = "Maximum passenger capacity cannot be negative!")
    private Integer maxPassengerCapacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qualification_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Qualification cannot be null!")
    private Qualification qualification;

    @OneToMany(mappedBy = "vehicleType")
    @ToString.Exclude
    private Set<Vehicle> vehicles = new HashSet<>();
}