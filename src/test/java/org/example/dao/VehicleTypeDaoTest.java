package org.example.dao;

import org.example.configuration.BaseIntegrationTest;
import org.example.entity.Qualification;
import org.example.entity.VehicleType;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleTypeDaoTest extends BaseIntegrationTest {

    @Test
    public void givenExistingVehicleTypeId_whenFindById_thenReturnVehicleType() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        VehicleType result = VehicleTypeDao.findById(vehicleType.getId());

        assertNotNull(result);
        assertEquals(vehicleType.getId(), result.getId());
        assertEquals(vehicleType.getName(), result.getName());
        assertEquals(vehicleType.getMaxLoadCapacity(), result.getMaxLoadCapacity());
        assertEquals(vehicleType.getMaxPassengerCapacity(), result.getMaxPassengerCapacity());
    }

    @Test
    public void givenExistingVehicleType_whenFindById_thenQualificationIsInitialized() {
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "TRUCK", categoryC.getId(), new BigDecimal("20000.00"), 2);

        VehicleType result = VehicleTypeDao.findById(vehicleType.getId());

        assertNotNull(result);
        assertNotNull(result.getQualification());
        assertTrue(Hibernate.isInitialized(result.getQualification()));
        assertEquals(categoryC.getId(), result.getQualification().getId());
        assertEquals(categoryC.getName(), result.getQualification().getName());
    }

    @Test
    public void givenNonExistingVehicleTypeId_whenFindById_thenReturnNull() {
        long nonExistingVehicleTypeId = 999L;

        VehicleType result = VehicleTypeDao.findById(nonExistingVehicleTypeId);

        assertNull(result);
    }

    @Test
    public void givenOpenSession_whenFindById_thenSessionRemainsOpenAndVehicleTypeIsManaged() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        try (Session session = sessionFactory.openSession()) {
            VehicleType result = VehicleTypeDao.findById(session, vehicleType.getId());

            assertNotNull(result);
            assertTrue(session.isOpen());
            assertTrue(session.contains(result));
            assertTrue(session.contains(result.getQualification()));
            assertEquals(vehicleType.getId(), result.getId());
            assertEquals(categoryB.getId(), result.getQualification().getId());
        }
    }

    @Test
    public void givenMultipleVehicleTypes_whenFindAll_thenReturnAllVehicleTypesWithQualifications() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        VehicleType car = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        VehicleType truck = testDataFactory.persistVehicleType(
                "TRUCK", categoryC.getId(), new BigDecimal("20000.00"), 2);

        List<VehicleType> vehicleTypes = VehicleTypeDao.findAll();

        assertEquals(2, vehicleTypes.size());

        VehicleType firstResult = vehicleTypes.stream()
                .filter(vehicleType -> vehicleType.getId() == car.getId())
                .findFirst()
                .orElseThrow();

        VehicleType secondResult = vehicleTypes.stream()
                .filter(vehicleType -> vehicleType.getId() == truck.getId())
                .findFirst()
                .orElseThrow();

        assertEquals(car.getId(), firstResult.getId());
        assertEquals(car.getName(), firstResult.getName());
        assertEquals(car.getMaxLoadCapacity(), firstResult.getMaxLoadCapacity());
        assertEquals(car.getMaxPassengerCapacity(), firstResult.getMaxPassengerCapacity());
        assertTrue(Hibernate.isInitialized(firstResult.getQualification()));
        assertEquals(categoryB.getId(), firstResult.getQualification().getId());
        assertEquals(categoryB.getName(), firstResult.getQualification().getName());

        assertEquals(truck.getId(), secondResult.getId());
        assertEquals(truck.getName(), secondResult.getName());
        assertEquals(truck.getMaxLoadCapacity(), secondResult.getMaxLoadCapacity());
        assertEquals(truck.getMaxPassengerCapacity(), secondResult.getMaxPassengerCapacity());
        assertTrue(Hibernate.isInitialized(secondResult.getQualification()));
        assertEquals(categoryC.getId(), secondResult.getQualification().getId());
        assertEquals(categoryC.getName(), secondResult.getQualification().getName());
    }

    @Test
    public void givenNoVehicleTypes_whenFindAll_thenReturnEmptyList() {
        List<VehicleType> vehicleTypes = VehicleTypeDao.findAll();

        assertTrue(vehicleTypes.isEmpty());
    }

    @Test
    public void givenUnsortedVehicleTypes_whenFindAll_thenReturnVehicleTypesOrderedByName() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification categoryD = testDataFactory.persistQualification("CATEGORY_D");

        testDataFactory.persistVehicleType(
                "TRUCK", categoryC.getId(), new BigDecimal("20000.00"), 2);

        testDataFactory.persistVehicleType(
                "VAN", categoryB.getId(), new BigDecimal("1500.00"), 8);

        testDataFactory.persistVehicleType(
                "BUS", categoryD.getId(), new BigDecimal("3000.00"), 80);

        testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        List<VehicleType> vehicleTypes = VehicleTypeDao.findAll();

        assertEquals(4, vehicleTypes.size());
        assertEquals("BUS", vehicleTypes.get(0).getName());
        assertEquals("CAR", vehicleTypes.get(1).getName());
        assertEquals("TRUCK", vehicleTypes.get(2).getName());
        assertEquals("VAN", vehicleTypes.get(3).getName());
    }
}