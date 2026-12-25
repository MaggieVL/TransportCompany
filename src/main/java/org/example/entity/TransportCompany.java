package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "transport_company")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class TransportCompany extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100, unique = true)
    private String name;

    @Column(name = "address", length = 150)
    private String address;

    @Column(name = "phone_number", nullable = false, length = 20, unique = true)
    private String phoneNumber;

    @Column(name = "email", nullable = false, length = 100, unique = true)
    private String email;

    @OneToMany(mappedBy = "transportCompany", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    private Set<Driver> drivers;

    @OneToMany(mappedBy = "transportCompany", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    private Set<Vehicle> vehicles;

    @OneToMany(mappedBy = "transportCompany", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    private Set<Trip> trips;

    @ManyToMany
    @JoinTable(
            name = "transport_company_has_client",
            joinColumns = @JoinColumn(name = "transport_company_id"),
            inverseJoinColumns = @JoinColumn(name = "client_person_id")
    )
    @ToString.Exclude
    private Set<Client> clients;
}