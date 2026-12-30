package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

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
public class Vehicle extends BaseEntity {

    @Column(name = "vehicle_number", nullable = false, length = 10)
    @NotBlank(message = "Vehicle number cannot be blank!")
    @Size(max = 10, message = "Vehicle number must not exceed 10 characters!")
    @Pattern(regexp = "^[A-Z0-9]+$",
            message = "Vehicle number must contain only uppercase Latin letters and digits!")
    private String vehicleNumber;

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
    private Set<Trip> trips;
}