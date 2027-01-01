package org.example.service.impl;

import jakarta.persistence.PersistenceException;
import org.example.dao.TransportCompanyDao;
import org.example.dao.VehicleDao;
import org.example.dto.VehicleDto;
import org.example.dto.VehicleResponseDto;
import org.example.entity.Vehicle;
import org.example.exception.DatabaseExceptionHandler;
import org.example.mapper.VehicleMapper;
import org.example.service.VehicleService;
import org.example.util.ValidationUtil;

import java.util.List;

public class VehicleServiceImpl implements VehicleService {

    @Override
    public VehicleResponseDto createVehicle(long transportCompanyId, VehicleDto dto) {
        ValidationUtil.validate(dto);

        Vehicle vehicle = VehicleMapper.toEntity(dto);

        try {
            VehicleDao.save(transportCompanyId, dto.getVehicleTypeId(), vehicle);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return VehicleMapper.toResponseDto(vehicle);
    }

    @Override
    public VehicleResponseDto getVehicleById(long id) {
        Vehicle vehicle = VehicleDao.findById(id);

        if (vehicle == null) {
            throw new IllegalArgumentException(
                    "Vehicle with id " + id + " does not exist!");
        }

        return VehicleMapper.toResponseDto(vehicle);
    }

    @Override
    public List<VehicleResponseDto> getAllVehicles() {
        return VehicleDao.findAll();
    }

    @Override
    public List<VehicleResponseDto> getVehiclesByTransportCompanyId(long transportCompanyId) {
        if (TransportCompanyDao.findById(transportCompanyId) == null) {
            throw new IllegalArgumentException(
                    "Transport company with id " + transportCompanyId + " does not exist!");
        }

        return VehicleDao.findByTransportCompanyId(transportCompanyId);
    }

    // Updates the vehicle number and type while preserving ownership and trip associations.
// TODO: Clarify with the lecturer whether vehicle type changes should be allowed
// for vehicles with existing trips.
    @Override
    public VehicleResponseDto updateVehicle(long id, VehicleDto dto) {
        ValidationUtil.validate(dto);

        Vehicle vehicle = VehicleMapper.toEntity(dto);

        try {
            VehicleDao.update(id, dto.getVehicleTypeId(), vehicle);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return getVehicleById(id);
    }

    // Currently performs physical deletion of the vehicle.
// TODO: Clarify the deletion strategy for vehicles with existing trips
// after consulting the lecturer.
    @Override
    public void deleteVehicle(long id) {
        try {
            VehicleDao.deleteById(id);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }
}