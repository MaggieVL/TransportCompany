package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.HashSet;

import java.util.Set;

@Entity
@Table(
        name = "qualification",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_qualification_name",
                        columnNames = "name"
                )
        }
)
@Getter
@Setter
@ToString(callSuper = true)
public class Qualification extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank(message = "Qualification name cannot be blank!")
    @Size(max = 100, message = "Qualification name must not exceed 100 characters!")
    private String name;

    @OneToMany(mappedBy = "qualification")
    @ToString.Exclude
    private Set<VehicleType> vehicleTypes = new HashSet<>();

    @ManyToMany(mappedBy = "qualifications")
    @ToString.Exclude
    private Set<Driver> drivers = new HashSet<>();

    @ManyToMany(mappedBy = "qualifications")
    @ToString.Exclude
    private Set<Trip> trips = new HashSet<>();
}