package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.HashSet;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "driver")
@Getter
@Setter
@ToString(callSuper = true)
@PrimaryKeyJoinColumn(name = "person_id")
public class Driver extends Person {

    @Column(name = "salary", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Salary cannot be null!")
    @DecimalMin(value = "500.00", inclusive = true,
            message = "Salary must be greater than or equal to 500.00!")
    @Digits(integer = 8, fraction = 2,
            message = "Salary must have at most 8 integer digits and 2 decimal places!")
    private BigDecimal salary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transport_company_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Transport company cannot be null!")
    private TransportCompany transportCompany;

    @OneToMany(mappedBy = "driver")
    @ToString.Exclude
    private Set<Trip> trips = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "driver_has_qualification",
            joinColumns = @JoinColumn(name = "driver_person_id"),
            inverseJoinColumns = @JoinColumn(name = "qualification_id")
    )
    @ToString.Exclude
    @NotEmpty(message = "Driver must have at least one qualification!")
    private Set<Qualification> qualifications = new HashSet<>();

    public void addQualification(Qualification qualification) {
        qualifications.add(qualification);
        qualification.getDrivers().add(this);
    }

    // Removes only the association between a driver and a qualification.
// TODO: Confirm with the lecturer how to handle qualification removal
// for drivers with existing trips.
    public void removeQualification(Qualification qualification) {
        qualifications.remove(qualification);
        qualification.getDrivers().remove(this);
    }
}
