package org.example.dao;

import org.example.configuration.BaseIntegrationTest;
import org.example.entity.Qualification;
import org.example.entity.TransportCompany;
import org.example.entity.Vehicle;
import org.example.entity.VehicleType;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import org.example.entity.Driver;
import org.example.entity.Trip;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.persistence.PersistenceException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.hibernate.Hibernate;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.example.dto.VehicleResponseDto;

import java.util.Comparator;
import java.util.List;

class VehicleDaoTest extends BaseIntegrationTest {

    @Test
    public void givenValidVehicle_whenSave_thenVehicleIsSaved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setLoadCapacity(new BigDecimal("400.00"));
        vehicle.setPassengerCapacity(1);

        VehicleDao.save(
                transportCompany.getId(),
                vehicleType.getId(),
                vehicle
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, vehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenSave_thenIllegalArgumentException() {
        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setLoadCapacity(new BigDecimal("400.00"));
        vehicle.setPassengerCapacity(1);

        long nonExistingCompanyId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.save(
                                nonExistingCompanyId,
                                vehicleType.getId(),
                                vehicle
                        );
                    }
                }
        );

        assertEquals(
                "Transport company with id " + nonExistingCompanyId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @Test
    public void givenNonExistingVehicleTypeId_whenSave_thenIllegalArgumentException() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setLoadCapacity(new BigDecimal("400.00"));
        vehicle.setPassengerCapacity(1);

        long nonExistingVehicleTypeId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.save(
                                transportCompany.getId(),
                                nonExistingVehicleTypeId,
                                vehicle
                        );
                    }
                }
        );

        assertEquals(
                "Vehicle type with id " + nonExistingVehicleTypeId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @Test
    public void givenDuplicateVehicleNumber_whenSave_thenPersistenceException() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle existingVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Vehicle duplicateVehicle = new Vehicle();
        duplicateVehicle.setVehicleNumber("CA1234AB");
        duplicateVehicle.setLoadCapacity(new BigDecimal("400.00"));
        duplicateVehicle.setPassengerCapacity(1);

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.save(
                                transportCompany.getId(),
                                vehicleType.getId(),
                                duplicateVehicle
                        );
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23505", ((SQLException) cause).getSQLState());

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(1L, vehicleCount);

            Vehicle vehicleFound =
                    session.find(Vehicle.class, existingVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
        }
    }

    @Test
    public void givenExistingVehicleId_whenFindById_thenReturnVehicleWithLoadedAssociations() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Vehicle vehicleFound = VehicleDao.findById(vehicle.getId());

        assertNotNull(vehicleFound);
        assertEquals(vehicle.getId(), vehicleFound.getId());
        assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
        assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
        assertEquals(1, vehicleFound.getPassengerCapacity());

        assertTrue(Hibernate.isInitialized(vehicleFound.getTransportCompany()));
        assertTrue(Hibernate.isInitialized(vehicleFound.getVehicleType()));
        assertTrue(Hibernate.isInitialized(
                vehicleFound.getVehicleType().getQualification()));

        assertEquals(transportCompany.getId(),
                vehicleFound.getTransportCompany().getId());
        assertEquals("Speed Transport",
                vehicleFound.getTransportCompany().getName());

        assertEquals(vehicleType.getId(),
                vehicleFound.getVehicleType().getId());
        assertEquals("TRUCK",
                vehicleFound.getVehicleType().getName());

        assertEquals(qualification.getId(),
                vehicleFound.getVehicleType().getQualification().getId());
        assertEquals("CATEGORY_C",
                vehicleFound.getVehicleType().getQualification().getName());
    }

    @Test
    public void givenNonExistingVehicleId_whenFindById_thenReturnNull() {
        long nonExistingVehicleId = 999L;

        Vehicle vehicleFound = VehicleDao.findById(nonExistingVehicleId);

        assertNull(vehicleFound);
    }

    @Test
    public void givenTwoVehicles_whenFindAll_thenReturnAllVehicleResponseDtos() {
        TransportCompany firstCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        TransportCompany secondCompany =
                testDataFactory.persistTransportCompany(
                        "Express Transport",
                        "+359888654321",
                        "express@example.com"
                );

        Qualification firstQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification secondQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType firstVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", firstQualification.getId());

        VehicleType secondVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", secondQualification.getId());

        Vehicle firstVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        firstCompany.getId(),
                        firstVehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        secondCompany.getId(),
                        secondVehicleType.getId()
                );

        List<VehicleResponseDto> vehicles = VehicleDao.findAll();

        assertEquals(2, vehicles.size());

        vehicles.sort(Comparator.comparing(VehicleResponseDto::getVehicleNumber));

        VehicleResponseDto firstVehicleDto = vehicles.get(0);
        VehicleResponseDto secondVehicleDto = vehicles.get(1);

        assertEquals(firstVehicle.getId(), firstVehicleDto.getId());
        assertEquals("CA1234AB", firstVehicleDto.getVehicleNumber());
        assertEquals(firstVehicleType.getId(), firstVehicleDto.getVehicleTypeId());
        assertEquals("TRUCK", firstVehicleDto.getVehicleTypeName());
        assertEquals(firstCompany.getId(), firstVehicleDto.getTransportCompanyId());
        assertEquals("Speed Transport", firstVehicleDto.getTransportCompanyName());
        assertEquals(firstQualification.getId(), firstVehicleDto.getRequiredQualificationId());
        assertEquals("CATEGORY_C", firstVehicleDto.getRequiredQualificationName());
        assertEquals(firstVehicle.getLoadCapacity(), firstVehicleDto.getLoadCapacity());
        assertEquals(firstVehicle.getPassengerCapacity(), firstVehicleDto.getPassengerCapacity());

        assertEquals(secondVehicle.getId(), secondVehicleDto.getId());
        assertEquals("CB5678CD", secondVehicleDto.getVehicleNumber());
        assertEquals(secondVehicleType.getId(), secondVehicleDto.getVehicleTypeId());
        assertEquals("BUS", secondVehicleDto.getVehicleTypeName());
        assertEquals(secondCompany.getId(), secondVehicleDto.getTransportCompanyId());
        assertEquals("Express Transport", secondVehicleDto.getTransportCompanyName());
        assertEquals(secondQualification.getId(), secondVehicleDto.getRequiredQualificationId());
        assertEquals("CATEGORY_D", secondVehicleDto.getRequiredQualificationName());
        assertEquals(secondVehicle.getLoadCapacity(), secondVehicleDto.getLoadCapacity());
        assertEquals(secondVehicle.getPassengerCapacity(), secondVehicleDto.getPassengerCapacity());
    }

    @Test
    public void givenNoVehicles_whenFindAll_thenReturnEmptyList() {
        List<VehicleResponseDto> vehicles = VehicleDao.findAll();

        assertNotNull(vehicles);
        assertTrue(vehicles.isEmpty());
    }

    @Test
    public void givenTwoCompaniesWithDifferentVehicles_whenFindByTransportCompanyId_thenReturnOnlyCompanyVehicles() {
        TransportCompany firstCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        TransportCompany secondCompany =
                testDataFactory.persistTransportCompany(
                        "Express Transport",
                        "+359888654321",
                        "express@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle firstVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        firstCompany.getId(),
                        vehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        firstCompany.getId(),
                        vehicleType.getId()
                );

        testDataFactory.persistVehicle(
                "CA9876AB",
                secondCompany.getId(),
                vehicleType.getId()
        );

        List<VehicleResponseDto> vehicles =
                VehicleDao.findByTransportCompanyId(firstCompany.getId());

        assertEquals(2, vehicles.size());

        vehicles.sort(Comparator.comparing(VehicleResponseDto::getVehicleNumber));

        VehicleResponseDto firstVehicleDto = vehicles.get(0);
        VehicleResponseDto secondVehicleDto = vehicles.get(1);

        assertEquals(firstVehicle.getId(), firstVehicleDto.getId());
        assertEquals("CA1234AB", firstVehicleDto.getVehicleNumber());
        assertEquals(firstCompany.getId(), firstVehicleDto.getTransportCompanyId());
        assertEquals("Speed Transport", firstVehicleDto.getTransportCompanyName());
        assertEquals(firstVehicle.getLoadCapacity(), firstVehicleDto.getLoadCapacity());
        assertEquals(firstVehicle.getPassengerCapacity(), firstVehicleDto.getPassengerCapacity());

        assertEquals(secondVehicle.getId(), secondVehicleDto.getId());
        assertEquals("CB5678CD", secondVehicleDto.getVehicleNumber());
        assertEquals(firstCompany.getId(), secondVehicleDto.getTransportCompanyId());
        assertEquals("Speed Transport", secondVehicleDto.getTransportCompanyName());
        assertEquals(secondVehicle.getLoadCapacity(), secondVehicleDto.getLoadCapacity());
        assertEquals(secondVehicle.getPassengerCapacity(), secondVehicleDto.getPassengerCapacity());
    }

    @Test
    public void givenCompanyWithoutVehicles_whenFindByTransportCompanyId_thenReturnEmptyList() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        List<VehicleResponseDto> vehicles =
                VehicleDao.findByTransportCompanyId(transportCompany.getId());

        assertNotNull(vehicles);
        assertTrue(vehicles.isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenFindByTransportCompanyId_thenReturnEmptyList() {
        long nonExistingCompanyId = 999L;

        List<VehicleResponseDto> vehicles =
                VehicleDao.findByTransportCompanyId(nonExistingCompanyId);

        assertNotNull(vehicles);
        assertTrue(vehicles.isEmpty());
    }

    @Test
    public void givenExistingVehicle_whenUpdate_thenVehicleIsUpdatedAndCompanyIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification originalQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification updatedQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", originalQualification.getId());

        VehicleType updatedVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", updatedQualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber("CB5678CD");
        updatedVehicle.setLoadCapacity(new BigDecimal("450.00"));
        updatedVehicle.setPassengerCapacity(2);

        VehicleDao.update(
                originalVehicle.getId(),
                updatedVehicleType.getId(),
                updatedVehicle
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CB5678CD", vehicleFound.getVehicleNumber());

            assertEquals(updatedVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("BUS",
                    vehicleFound.getVehicleType().getName());

            assertEquals(updatedQualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_D",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());

            assertEquals(new BigDecimal("450.00"), vehicleFound.getLoadCapacity());
            assertEquals(2, vehicleFound.getPassengerCapacity());
        }
    }

    @Test
    public void givenNonExistingVehicleId_whenUpdate_thenIllegalArgumentException() {
        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber("CB5678CD");
        updatedVehicle.setLoadCapacity(new BigDecimal("450.00"));
        updatedVehicle.setPassengerCapacity(2);

        long nonExistingVehicleId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.update(
                                nonExistingVehicleId,
                                vehicleType.getId(),
                                updatedVehicle
                        );
                    }
                }
        );

        assertEquals(
                "Vehicle with id " + nonExistingVehicleId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @Test
    public void givenNonExistingVehicleTypeId_whenUpdate_thenOriginalVehicleIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber("CB5678CD");
        updatedVehicle.setLoadCapacity(new BigDecimal("450.00"));
        updatedVehicle.setPassengerCapacity(2);

        long nonExistingVehicleTypeId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.update(
                                originalVehicle.getId(),
                                nonExistingVehicleTypeId,
                                updatedVehicle
                        );
                    }
                }
        );

        assertEquals(
                "Vehicle type with id " + nonExistingVehicleTypeId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());

            assertEquals(originalVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    vehicleFound.getVehicleType().getName());

            assertEquals(qualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());

            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
        }
    }

    @Test
    public void givenDuplicateVehicleNumber_whenUpdate_thenTransactionIsRolledBack() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification originalQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification updatedQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", originalQualification.getId());

        VehicleType updatedVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", updatedQualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        transportCompany.getId(),
                        updatedVehicleType.getId()
                );

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber(secondVehicle.getVehicleNumber());
        updatedVehicle.setLoadCapacity(new BigDecimal("450.00"));
        updatedVehicle.setPassengerCapacity(2);

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.update(
                                originalVehicle.getId(),
                                updatedVehicleType.getId(),
                                updatedVehicle
                        );
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23505", ((SQLException) cause).getSQLState());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());

            assertEquals(originalVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    vehicleFound.getVehicleType().getName());

            assertEquals(originalQualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());

            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
        }
    }

    @Test
    public void givenUnchangedVehicleNumber_whenUpdate_thenVehicleTypeIsUpdated() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification originalQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification updatedQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", originalQualification.getId());

        VehicleType updatedVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", updatedQualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber(originalVehicle.getVehicleNumber());
        updatedVehicle.setLoadCapacity(new BigDecimal("400.00"));
        updatedVehicle.setPassengerCapacity(1);

        VehicleDao.update(
                originalVehicle.getId(),
                updatedVehicleType.getId(),
                updatedVehicle
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());

            assertEquals(updatedVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("BUS",
                    vehicleFound.getVehicleType().getName());

            assertEquals(updatedQualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_D",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());
        }
    }

    @Test
    public void givenUnchangedVehicleType_whenUpdate_thenVehicleNumberIsUpdated() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber("CB5678CD");
        updatedVehicle.setLoadCapacity(new BigDecimal("400.00"));
        updatedVehicle.setPassengerCapacity(1);

        VehicleDao.update(
                originalVehicle.getId(),
                vehicleType.getId(),
                updatedVehicle
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CB5678CD", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());

            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    vehicleFound.getVehicleType().getName());

            assertEquals(qualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());
        }
    }

    @Test
    public void givenOnlyLoadCapacityChanged_whenUpdate_thenOtherVehicleDataIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle originalVehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), vehicleType.getId(),
                new BigDecimal("400.00"), 4);

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber(originalVehicle.getVehicleNumber());
        updatedVehicle.setLoadCapacity(new BigDecimal("450.00"));
        updatedVehicle.setPassengerCapacity(originalVehicle.getPassengerCapacity());

        VehicleDao.update(originalVehicle.getId(), vehicleType.getId(), updatedVehicle);

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound = session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals(originalVehicle.getVehicleNumber(), vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("450.00"), vehicleFound.getLoadCapacity());
            assertEquals(originalVehicle.getPassengerCapacity(), vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(), vehicleFound.getVehicleType().getId());
            assertEquals(company.getId(), vehicleFound.getTransportCompany().getId());
        }
    }

    @Test
    public void givenOnlyPassengerCapacityChanged_whenUpdate_thenOtherVehicleDataIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle originalVehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), vehicleType.getId(),
                new BigDecimal("400.00"), 4);

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber(originalVehicle.getVehicleNumber());
        updatedVehicle.setLoadCapacity(originalVehicle.getLoadCapacity());
        updatedVehicle.setPassengerCapacity(6);

        VehicleDao.update(originalVehicle.getId(), vehicleType.getId(), updatedVehicle);

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound = session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals(originalVehicle.getVehicleNumber(), vehicleFound.getVehicleNumber());
            assertEquals(originalVehicle.getLoadCapacity(), vehicleFound.getLoadCapacity());
            assertEquals(6, vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(), vehicleFound.getVehicleType().getId());
            assertEquals(company.getId(), vehicleFound.getTransportCompany().getId());
        }
    }

    // Verifies that updating the vehicle number preserves existing trip associations.
// TODO: Clarify with the lecturer whether vehicle type changes should be allowed
// for vehicles with existing trips and update this test accordingly.
    @Test
    public void givenVehicleWithExistingTrip_whenUpdate_thenTripAssociationIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Driver driver =
                testDataFactory.persistDriver(
                        "Ivan",
                        "Ivanov",
                        "+359887123456",
                        new BigDecimal("2500.00"),
                        transportCompany.getId(),
                        Set.of(qualification.getId())
                );

        Trip trip =
                testDataFactory.persistTrip(
                        transportCompany.getId(),
                        driver.getId(),
                        originalVehicle.getId()
                );

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setVehicleNumber("CB5678CD");
        updatedVehicle.setLoadCapacity(new BigDecimal("400.00"));
        updatedVehicle.setPassengerCapacity(1);

        VehicleDao.update(
                originalVehicle.getId(),
                vehicleType.getId(),
                updatedVehicle
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CB5678CD", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());

            Trip tripFound = session.find(Trip.class, trip.getId());

            assertNotNull(tripFound);
            assertEquals(trip.getId(), tripFound.getId());
            assertEquals(originalVehicle.getId(),
                    tripFound.getVehicle().getId());
            assertEquals("CB5678CD",
                    tripFound.getVehicle().getVehicleNumber());
            assertEquals(driver.getId(), tripFound.getDriver().getId());
            assertEquals(transportCompany.getId(),
                    tripFound.getTransportCompany().getId());

        }
    }

    // Verifies the current physical deletion of a vehicle without associated trips.
// TODO: Review this test after clarifying the deletion strategy with the lecturer.
    @Test
    public void givenExistingVehicleWithoutTrips_whenDeleteById_thenVehicleIsDeleted() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        VehicleDao.deleteById(vehicle.getId());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, vehicle.getId());

            assertNull(vehicleFound);

            assertNotNull(session.find(
                    TransportCompany.class, transportCompany.getId()));

            assertNotNull(session.find(
                    VehicleType.class, vehicleType.getId()));

            assertNotNull(session.find(
                    Qualification.class, qualification.getId()));
        }
    }

    // Verifies that deleting a non-existing vehicle throws an IllegalArgumentException.
// TODO: Review this test after clarifying the deletion strategy with the lecturer.
    @Test
    public void givenNonExistingVehicleId_whenDeleteById_thenIllegalArgumentException() {
        long nonExistingVehicleId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.deleteById(nonExistingVehicleId);
                    }
                }
        );

        assertEquals(
                "Vehicle with id " + nonExistingVehicleId + " does not exist!",
                exception.getMessage()
        );
    }

    // Verifies that deleting a vehicle with an existing trip violates
// the foreign key constraint and rolls back the transaction.
// TODO: Review this test after clarifying the deletion strategy
// for vehicles with existing trips with the lecturer.
    @Test
    public void givenVehicleWithExistingTrip_whenDeleteById_thenTransactionIsRolledBack() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Driver driver =
                testDataFactory.persistDriver(
                        "Ivan",
                        "Ivanov",
                        "+359887123456",
                        new BigDecimal("2500.00"),
                        transportCompany.getId(),
                        Set.of(qualification.getId())
                );

        Trip trip =
                testDataFactory.persistTrip(
                        transportCompany.getId(),
                        driver.getId(),
                        vehicle.getId()
                );

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        VehicleDao.deleteById(vehicle.getId());
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23503", ((SQLException) cause).getSQLState());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, vehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(vehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());

            Trip tripFound = session.find(Trip.class, trip.getId());

            assertNotNull(tripFound);
            assertEquals(trip.getId(), tripFound.getId());
            assertEquals(vehicle.getId(), tripFound.getVehicle().getId());
            assertEquals(driver.getId(), tripFound.getDriver().getId());
            assertEquals(transportCompany.getId(),
                    tripFound.getTransportCompany().getId());
        }
    }

    // Verifies that deleting one vehicle preserves the other vehicle
// and their shared transport company, vehicle type and qualification.
// TODO: Review this test after clarifying the deletion strategy with the lecturer.
    @Test
    public void givenTwoVehiclesWithSharedAssociations_whenDeleteById_thenOtherVehicleIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle firstVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        VehicleDao.deleteById(firstVehicle.getId());

        try (Session session = sessionFactory.openSession()) {
            Vehicle firstVehicleFound =
                    session.find(Vehicle.class, firstVehicle.getId());

            assertNull(firstVehicleFound);

            Vehicle secondVehicleFound =
                    session.find(Vehicle.class, secondVehicle.getId());

            assertNotNull(secondVehicleFound);
            assertEquals(secondVehicle.getId(), secondVehicleFound.getId());
            assertEquals("CB5678CD", secondVehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), secondVehicleFound.getLoadCapacity());
            assertEquals(1, secondVehicleFound.getPassengerCapacity());

            assertEquals(transportCompany.getId(),
                    secondVehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    secondVehicleFound.getTransportCompany().getName());

            assertEquals(vehicleType.getId(),
                    secondVehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    secondVehicleFound.getVehicleType().getName());

            assertEquals(qualification.getId(),
                    secondVehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    secondVehicleFound.getVehicleType().getQualification().getName());

            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(1L, vehicleCount);
        }
    }
}
