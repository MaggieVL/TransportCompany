package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicle_type")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class VehicleType extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100, unique = true)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qualification_id", nullable = false)
    @ToString.Exclude
    private Qualification qualification;
}