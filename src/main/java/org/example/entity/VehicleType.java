package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "vehicle_type")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class VehicleType extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100, unique = true)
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
    private Set<Vehicle> vehicles;
}