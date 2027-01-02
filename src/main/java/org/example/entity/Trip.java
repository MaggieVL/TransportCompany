package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.validator.ValidTripDates;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "trip")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@Builder
@ValidTripDates
public class Trip extends BaseEntity {

    @Column(name = "origin", nullable = false, length = 100)
    @NotBlank(message = "Origin cannot be blank!")
    @Size(max = 100, message = "Origin must not exceed 100 characters!")
    @Pattern(regexp = "^[A-Z][a-zA-Z]*(?:[ '-][a-zA-Z]+)*$",
            message = "Origin must be a valid city name!")
    private String origin;

    @Column(name = "destination", nullable = false, length = 100)
    @NotBlank(message = "Destination cannot be blank!")
    @Size(max = 100, message = "Destination must not exceed 100 characters!")
    @Pattern(regexp = "^[A-Z][a-zA-Z]*(?:[ '-][a-zA-Z]+)*$",
            message = "Destination must be a valid city name!")
    private String destination;

    @Column(name = "start_date", nullable = false)
    @NotNull(message = "Start date cannot be null!")
    @PastOrPresent(message = "Start date cannot be in the future!")
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    @NotNull(message = "End date cannot be null!")
    @PastOrPresent(message = "End date cannot be in the future!")
    private LocalDateTime endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transport_company_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Transport company cannot be null!")
    private TransportCompany transportCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_person_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Driver cannot be null!")
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    @ToString.Exclude
    @NotNull(message = "Vehicle cannot be null!")
    private Vehicle vehicle;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    @Builder.Default
    private Set<Cargo> cargoes = new HashSet<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    @Builder.Default
    private Set<TripClient> tripClients = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "trip_has_qualification",
            joinColumns = @JoinColumn(name = "trip_id"),
            inverseJoinColumns = @JoinColumn(name = "qualification_id")
    )
    @ToString.Exclude
    @Builder.Default
    private Set<Qualification> qualifications = new HashSet<>();

    public void addCargo(Cargo cargo) {
        cargoes.add(cargo);
        cargo.setTrip(this);
    }

    public void addTripClient(TripClient tripClient) {
        tripClients.add(tripClient);
        tripClient.setTrip(this);
    }

    public void addQualification(Qualification qualification) {
        qualifications.add(qualification);
        qualification.getTrips().add(this);
    }
}