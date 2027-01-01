package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qualification_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Qualification cannot be null!")
    private Qualification qualification;

    @OneToMany(mappedBy = "vehicleType")
    @ToString.Exclude
    private Set<Vehicle> vehicles = new HashSet<>();
}