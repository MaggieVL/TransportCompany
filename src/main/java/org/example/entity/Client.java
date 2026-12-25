package org.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Entity
@Table(name = "client")
@Getter
@Setter
@ToString(callSuper = true)
@PrimaryKeyJoinColumn(name = "person_id")
public class Client extends Person {

    @Column(name = "email", nullable = false, length = 100, unique = true)
    private String email;

    @OneToMany(mappedBy = "client")
    @ToString.Exclude
    private Set<Cargo> cargoes;

    @OneToMany(mappedBy = "client")
    @ToString.Exclude
    private Set<TripClient> tripClients;

    @ManyToMany(mappedBy = "clients")
    @ToString.Exclude
    private Set<TransportCompany> transportCompanies;
}