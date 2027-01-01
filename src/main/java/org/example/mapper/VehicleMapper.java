package org.example.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.dto.VehicleDto;
import org.example.dto.VehicleResponseDto;
import org.example.entity.Qualification;
import org.example.entity.TransportCompany;
import org.example.entity.Vehicle;
import org.example.entity.VehicleType;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleMapper {

    public static Vehicle toEntity(VehicleDto dto) {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber(dto.getVehicleNumber());

        return vehicle;
    }

    public static VehicleDto toDto(Vehicle vehicle) {
        return VehicleDto.builder()
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleTypeId(vehicle.getVehicleType().getId())
                .build();
    }

    public static VehicleResponseDto toResponseDto(Vehicle vehicle) {
        VehicleType vehicleType = vehicle.getVehicleType();
        TransportCompany transportCompany = vehicle.getTransportCompany();
        Qualification qualification = vehicleType.getQualification();

        return new VehicleResponseDto(
                vehicle.getId(),
                vehicle.getVehicleNumber(),
                vehicleType.getId(),
                vehicleType.getName(),
                transportCompany.getId(),
                transportCompany.getName(),
                qualification.getId(),
                qualification.getName()
        );
    }
}