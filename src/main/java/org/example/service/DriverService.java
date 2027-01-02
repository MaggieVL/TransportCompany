package org.example.service;

import org.example.dto.DriverDto;
import org.example.dto.DriverResponseDto;

import java.util.List;

public interface DriverService {

    DriverResponseDto createDriver(long transportCompanyId, DriverDto dto);

    DriverResponseDto getDriverById(long id);

    List<DriverResponseDto> getAllDrivers();

    List<DriverResponseDto> getDriversByTransportCompanyId(long transportCompanyId);

    // TODO: Ask the lecturer whether existing trips restrict qualification removal during updates.
    DriverResponseDto updateDriver(long id, DriverDto dto);

    void addQualificationToDriver(long driverId, long qualificationId);

    // TODO: Ask the lecturer whether existing trips restrict qualification removal.
    void removeQualificationFromDriver(long driverId, long qualificationId);

    // TODO: Confirm with the lecturer how to handle drivers with existing trips.
    void deleteDriver(long id);
}