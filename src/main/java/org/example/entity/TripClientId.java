package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class TripClientId implements Serializable {

    @Column(name = "trip_id", nullable = false)
    private long tripId;

    @Column(name = "client_person_id", nullable = false)
    private long clientPersonId;
}