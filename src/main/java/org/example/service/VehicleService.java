package org.example.service;

import org.example.dto.VehicleDto;
import org.example.dto.VehicleResponseDto;

import java.util.List;

public interface VehicleService {

    VehicleResponseDto createVehicle(long transportCompanyId, VehicleDto dto);

    VehicleResponseDto getVehicleById(long id);

    List<VehicleResponseDto> getAllVehicles();

    List<VehicleResponseDto> getVehiclesByTransportCompanyId(long transportCompanyId);

    // TODO: Ask the lecturer whether vehicles with existing trips can change type.
    VehicleResponseDto updateVehicle(long id, VehicleDto dto);

    // TODO: Confirm with the lecturer how to handle deletion of vehicles with existing trips.
    void deleteVehicle(long id);
}