package org.example.service.impl;

import jakarta.persistence.PersistenceException;
import org.example.constants.QualificationConstants;
import org.example.dao.DriverDao;
import org.example.dao.QualificationDao;
import org.example.dao.TransportCompanyDao;
import org.example.dto.DriverDto;
import org.example.dto.DriverResponseDto;
import org.example.entity.Driver;
import org.example.entity.Qualification;
import org.example.exception.DatabaseExceptionHandler;
import org.example.mapper.DriverMapper;
import org.example.mapper.QualificationMapper;
import org.example.service.DriverService;
import org.example.util.ValidationUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DriverServiceImpl implements DriverService {

    @Override
    public DriverResponseDto createDriver(long transportCompanyId, DriverDto dto) {
        ValidationUtil.validate(dto);
        validateDrivingCategory(dto.getQualificationIds());

        Driver driver = DriverMapper.toEntity(dto);

        try {
            DriverDao.save(transportCompanyId, dto.getQualificationIds(), driver);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return DriverMapper.toResponseDto(driver);
    }

    @Override
    public DriverResponseDto getDriverById(long id) {
        Driver driver = DriverDao.findById(id);

        if (driver == null) {
            throw new IllegalArgumentException(
                    "Driver with id " + id + " does not exist!");
        }

        return DriverMapper.toResponseDto(driver);
    }

    @Override
    public List<DriverResponseDto> getAllDrivers() {
        return DriverDao.findAll().stream()
                .map(DriverMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<DriverResponseDto> getDriversByTransportCompanyId(long transportCompanyId) {
        if (TransportCompanyDao.findById(transportCompanyId) == null) {
            throw new IllegalArgumentException(
                    "Transport company with id " + transportCompanyId + " does not exist!");
        }

        return DriverDao.findByTransportCompanyId(transportCompanyId).stream()
                .map(DriverMapper::toResponseDto)
                .toList();
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict qualification removal during driver updates.
    @Override
    public DriverResponseDto updateDriver(long id, DriverDto dto) {
        ValidationUtil.validate(dto);
        validateDrivingCategory(dto.getQualificationIds());

        Driver driver = DriverMapper.toEntity(dto);

        try {
            DriverDao.update(id, dto.getQualificationIds(), driver);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return getDriverById(id);
    }

    @Override
    public void addQualificationToDriver(long driverId, long qualificationId) {
        try {
            DriverDao.addQualificationToDriver(driverId, qualificationId);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict qualification removal.
    @Override
    public void removeQualificationFromDriver(long driverId, long qualificationId) {
        Driver driver = DriverDao.findById(driverId);

        if (driver == null) {
            throw new IllegalArgumentException(
                    "Driver with id " + driverId + " does not exist!");
        }

        Set<Long> remainingQualificationIds = new HashSet<>(
                QualificationMapper.toIds(driver.getQualifications()));

        if (remainingQualificationIds.remove(qualificationId)) {
            validateDrivingCategory(remainingQualificationIds);
        }

        try {
            DriverDao.removeQualificationFromDriver(driverId, qualificationId);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }

    // Currently performs physical deletion of the driver.
// TODO: Confirm with the lecturer how to handle
// the deletion of drivers with existing trips.
    @Override
    public void deleteDriver(long id) {
        try {
            DriverDao.deleteById(id);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }

    private void validateDrivingCategory(Set<Long> qualificationIds) {
        Set<Qualification> qualifications =
                QualificationDao.findByIds(qualificationIds);

        for (Qualification qualification : qualifications) {
            if (QualificationConstants.DRIVING_CATEGORIES
                    .contains(qualification.getName())) {
                return;
            }
        }

        throw new IllegalArgumentException(
                "Driver must have at least one driving category!");
    }
}