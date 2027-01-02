package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "transport_company",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_transport_company_name",
                        columnNames = "name"
                ),
                @UniqueConstraint(
                        name = "uq_transport_company_phone_number",
                        columnNames = "phone_number"
                ),
                @UniqueConstraint(
                        name = "uq_transport_company_email",
                        columnNames = "email"
                )
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@Builder
public class TransportCompany extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank(message = "Company name cannot be blank!")
    @Size(max = 100, message = "Company name must not exceed 100 characters!")
    @Pattern(regexp = "^([A-Z0-9]).*",
            message = "Company name must start with an uppercase Latin letter or a digit!")
    private String name;

    @Column(name = "address", length = 150)
    @Size(max = 150, message = "Company address must not exceed 150 characters!")
    private String address;

    @Column(name = "phone_number", nullable = false, length = 20)
    @NotBlank(message = "Phone number cannot be blank!")
    @Pattern(regexp = "^\\+[1-9][0-9]{6,14}$",
            message = "Phone number must start with + and contain 7 to 15 digits!")
    private String phoneNumber;

    @Column(name = "email", nullable = false, length = 100)
    @NotBlank(message = "Email cannot be blank!")
    @Size(max = 100, message = "Email must not exceed 100 characters!")
    @Email(message = "Invalid email format!")
    private String email;

    @OneToMany(mappedBy = "transportCompany", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    @Builder.Default
    private Set<Driver> drivers = new HashSet<>();

    @OneToMany(mappedBy = "transportCompany", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    @Builder.Default
    private Set<Vehicle> vehicles = new HashSet<>();

    @OneToMany(mappedBy = "transportCompany", cascade = CascadeType.PERSIST)
    @ToString.Exclude
    @Builder.Default
    private Set<Trip> trips = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "transport_company_has_client",
            joinColumns = @JoinColumn(name = "transport_company_id"),
            inverseJoinColumns = @JoinColumn(name = "client_person_id")
    )
    @ToString.Exclude
    @Builder.Default
    private Set<Client> clients = new HashSet<>();

    public void addClient(Client client) {
        clients.add(client);
        client.getTransportCompanies().add(this);
    }

    public void removeClient(Client client) {
        clients.remove(client);
        client.getTransportCompanies().remove(this);
    }
}