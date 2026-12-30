package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
    private Set<Cargo> cargoes;

    @OneToMany(mappedBy = "client")
    @ToString.Exclude
    private Set<TripClient> tripClients;

    @ManyToMany(mappedBy = "clients")
    @ToString.Exclude
    private Set<TransportCompany> transportCompanies;
}