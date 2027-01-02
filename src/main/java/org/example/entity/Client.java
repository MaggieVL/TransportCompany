package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "client",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_client_email",
                        columnNames = "email"
                )
        }
)
@Getter
@Setter
@ToString(callSuper = true)
@PrimaryKeyJoinColumn(name = "person_id")
public class Client extends Person {

    @Column(name = "email", nullable = false, length = 100)
    @NotBlank(message = "Email cannot be blank!")
    @Size(max = 100, message = "Email must not exceed 100 characters!")
    @Email(message = "Email must be valid!")
    private String email;

    @OneToMany(mappedBy = "client")
    @ToString.Exclude
    private Set<Cargo> cargoes = new HashSet<>();

    @OneToMany(mappedBy = "client")
    @ToString.Exclude
    private Set<TripClient> tripClients = new HashSet<>();

    @ManyToMany(mappedBy = "clients")
    @ToString.Exclude
    private Set<TransportCompany> transportCompanies = new HashSet<>();
}