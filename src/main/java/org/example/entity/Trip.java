package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "trip")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Trip extends BaseEntity {

    @Column(name = "origin", nullable = false, length = 100)
    private String origin;

    @Column(name = "destination", nullable = false, length = 100)
    private String destination;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transport_company_id", nullable = false)
    @ToString.Exclude
    private TransportCompany transportCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_person_id", nullable = false)
    @ToString.Exclude
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    @ToString.Exclude
    private Vehicle vehicle;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    private Set<Cargo> cargoes;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    private Set<TripClient> tripClients;

    @ManyToMany
    @JoinTable(
            name = "trip_has_qualification",
            joinColumns = @JoinColumn(name = "trip_id"),
            inverseJoinColumns = @JoinColumn(name = "qualification_id")
    )
    @ToString.Exclude
    private Set<Qualification> qualifications;
}