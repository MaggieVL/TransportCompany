package org.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
    private BigDecimal salary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transport_company_id", nullable = false)
    @ToString.Exclude
    private TransportCompany transportCompany;

    @OneToMany(mappedBy = "driver")
    @ToString.Exclude
    private Set<Trip> trips;

    @ManyToMany
    @JoinTable(
            name = "driver_has_qualification",
            joinColumns = @JoinColumn(name = "driver_person_id"),
            inverseJoinColumns = @JoinColumn(name = "qualification_id")
    )
    @ToString.Exclude
    private Set<Qualification> qualifications;
}
