package org.example.dao;

import jakarta.persistence.PersistenceException;
import org.example.configuration.BaseIntegrationTest;
import org.example.entity.*;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class DriverDaoTest extends BaseIntegrationTest {

    @Test
    public void givenDriverWithOneQualification_whenSave_thenDriverAndLinkArePersisted() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Qualification category =
                testDataFactory.persistQualification("CATEGORY_C");

        Driver driver = new Driver();
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));

        DriverDao.save(company.getId(), Set.of(category.getId()), driver);

        try (Session session = sessionFactory.openSession()) {
            Driver saved = session.find(Driver.class, driver.getId());

            assertNotNull(saved);
            assertEquals("Ivan", saved.getFirstName());
            assertEquals("Ivanov", saved.getLastName());
            assertEquals("+359888123456", saved.getPhoneNumber());
            assertEquals(new BigDecimal("2500.50"), saved.getSalary());
            assertEquals(company.getId(), saved.getTransportCompany().getId());

            List<Long> qualificationIds = session.createNativeQuery(
                            "SELECT qualification_id FROM driver_has_qualification " +
                                    "WHERE driver_person_id = :driverId",
                            Long.class)
                    .setParameter("driverId", driver.getId())
                    .getResultList();

            assertEquals(List.of(category.getId()), qualificationIds);
        }
    }

    @Test
    public void givenDriverWithMultipleQualifications_whenSave_thenAllLinksArePersisted() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification tanker = testDataFactory.persistQualification("TANKER_TRANSPORT");

        Set<Long> expectedIds = Set.of(
                category.getId(),
                hazmat.getId(),
                tanker.getId()
        );

        Driver driver = new Driver();
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));

        DriverDao.save(company.getId(), expectedIds, driver);

        try (Session session = sessionFactory.openSession()) {
            List<Long> savedIds = session.createNativeQuery(
                            "SELECT qualification_id FROM driver_has_qualification " +
                                    "WHERE driver_person_id = :driverId",
                            Long.class)
                    .setParameter("driverId", driver.getId())
                    .getResultList();

            assertEquals(expectedIds.size(), savedIds.size());
            assertEquals(expectedIds, Set.copyOf(savedIds));
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenSave_thenThrowExceptionAndPersistNoDriverData() {
        long companyId = 999L;

        Qualification category =
                testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> qualificationIds = Set.of(category.getId());

        Driver driver = new Driver();
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.save(companyId, qualificationIds, driver)
        );

        assertEquals(
                "Transport company with id " + companyId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM person", Long.class)
                    .getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver", Long.class)
                    .getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver_has_qualification", Long.class)
                    .getSingleResult());
        }
    }

    @ParameterizedTest
    @NullAndEmptySource
    public void givenNullOrEmptyQualificationIds_whenSave_thenThrowExceptionAndPersistNoDriverData(
            Set<Long> qualificationIds) {

        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Driver driver = new Driver();
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.save(company.getId(), qualificationIds, driver)
        );

        assertEquals("Driver must have at least one qualification!",
                exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            assertEquals(0L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM person", Long.class).getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM driver", Long.class).getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM driver_has_qualification", Long.class).getSingleResult());
        }
    }

    @Test
    public void givenExistingAndMissingQualificationIds_whenSave_thenThrowExceptionAndPersistNoDriverData() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        long missingId = category.getId() + 1;

        Set<Long> qualificationIds = Set.of(category.getId(), missingId);

        Driver driver = new Driver();
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.save(company.getId(), qualificationIds, driver)
        );

        assertEquals("Unknown qualification IDs: [" + missingId + "]",
                exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            assertEquals(0L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM person", Long.class).getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM driver", Long.class).getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM driver_has_qualification", Long.class).getSingleResult());
        }
    }

    @Test
    public void givenDuplicatePhoneNumber_whenSave_thenTransactionIsRolledBack() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> ids = Set.of(category.getId());

        Driver original = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), ids);

        Driver duplicate = new Driver();
        duplicate.setFirstName("Petar");
        duplicate.setLastName("Petrov");
        duplicate.setPhoneNumber(original.getPhoneNumber());
        duplicate.setSalary(new BigDecimal("2800.00"));

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> DriverDao.save(company.getId(), ids, duplicate)
        );

        assertEquals("23505", exception.getSQLState());

        try (Session session = sessionFactory.openSession()) {
            assertEquals(1L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM person", Long.class).getSingleResult());

            assertEquals(1L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM driver", Long.class).getSingleResult());

            assertEquals(1L, session.createNativeQuery(
                    "SELECT COUNT(*) FROM driver_has_qualification", Long.class).getSingleResult());

            Driver saved = session.find(Driver.class, original.getId());

            assertNotNull(saved);
            assertEquals("Ivan", saved.getFirstName());
            assertEquals(original.getPhoneNumber(), saved.getPhoneNumber());
            assertEquals(category.getId(), saved.getQualifications().iterator().next().getId());
        }
    }

    @Test
    public void givenExistingDriverId_whenFindById_thenCompanyAndQualificationsAreLoaded() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> ids = Set.of(category.getId(), hazmat.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), ids);

        Driver found = DriverDao.findById(driver.getId());

        assertNotNull(found);
        assertEquals(driver.getId(), found.getId());

        assertTrue(Hibernate.isInitialized(found.getTransportCompany()));
        assertTrue(Hibernate.isInitialized(found.getQualifications()));

        assertEquals(company.getId(), found.getTransportCompany().getId());
        assertEquals(company.getName(), found.getTransportCompany().getName());

        Set<String> names = found.getQualifications().stream()
                .map(Qualification::getName)
                .collect(Collectors.toSet());

        assertEquals(Set.of("CATEGORY_C", "HAZMAT"), names);
    }

    @Test
    public void givenNonExistingDriverId_whenFindById_thenReturnNull() {
        Driver found = DriverDao.findById(999L);

        assertNull(found);
    }

    @Test
    public void givenTwoDriversWithDifferentQualifications_whenFindAll_thenReturnBothWithCorrectQualifications() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "office@example.com");

        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification categoryD = testDataFactory.persistQualification("CATEGORY_D");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver ivan = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456", new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryC.getId(), hazmat.getId()));

        Driver petar = testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321", new BigDecimal("2800.00"),
                company.getId(), Set.of(categoryD.getId()));

        List<Driver> drivers = DriverDao.findAll();

        assertEquals(2, drivers.size());

        Map<Long, Set<String>> qualificationsByDriverId = drivers.stream()
                .collect(Collectors.toMap(
                        Driver::getId,
                        driver -> driver.getQualifications().stream()
                                .map(Qualification::getName)
                                .collect(Collectors.toSet())
                ));

        assertEquals(Set.of("CATEGORY_C", "HAZMAT"),
                qualificationsByDriverId.get(ivan.getId()));

        assertEquals(Set.of("CATEGORY_D"),
                qualificationsByDriverId.get(petar.getId()));
    }

    @Test
    public void givenNoDrivers_whenFindAll_thenReturnEmptyList() {
        List<Driver> drivers = DriverDao.findAll();

        assertNotNull(drivers);
        assertTrue(drivers.isEmpty());
    }

    @Test
    public void givenDriverWithMultipleQualifications_whenFindAll_thenDriverIsReturnedOnlyOnce() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> qualificationIds = Set.of(
                categoryB.getId(), categoryC.getId(), hazmat.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), qualificationIds);

        List<Driver> drivers = DriverDao.findAll();

        assertEquals(1, drivers.size());

        Driver foundDriver = drivers.get(0);

        assertEquals(driver.getId(), foundDriver.getId());
        assertTrue(Hibernate.isInitialized(foundDriver.getQualifications()));
        assertEquals(3, foundDriver.getQualifications().size());

        Set<Long> actualQualificationIds = new HashSet<>();

        for (Qualification qualification : foundDriver.getQualifications()) {
            actualQualificationIds.add(qualification.getId());
        }

        assertEquals(qualificationIds, actualQualificationIds);
    }

    @Test
    public void givenTwoCompaniesWithDifferentDrivers_whenFindByTransportCompanyId_thenReturnOnlyCompanyDrivers() {
        TransportCompany sofia = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        TransportCompany varna = testDataFactory.persistTransportCompany(
                "Varna Transport", "+359888333444", "varna@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> ids = Set.of(category.getId());

        Driver ivan = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), sofia.getId(), ids);

        Driver petar = testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321",
                new BigDecimal("2800.00"), sofia.getId(), ids);

        Driver maria = testDataFactory.persistDriver(
                "Maria", "Petrova", "+359888555666",
                new BigDecimal("2600.00"), varna.getId(), ids);

        List<Driver> sofiaDrivers = DriverDao.findByTransportCompanyId(sofia.getId());
        List<Driver> varnaDrivers = DriverDao.findByTransportCompanyId(varna.getId());

        assertEquals(2, sofiaDrivers.size());

        assertEquals(Set.of(ivan.getId(), petar.getId()),
                sofiaDrivers.stream()
                        .map(Driver::getId)
                        .collect(Collectors.toSet()));

        assertEquals(1, varnaDrivers.size());
        assertEquals(maria.getId(), varnaDrivers.get(0).getId());
    }

    @Test
    public void givenCompanyWithoutDrivers_whenFindByTransportCompanyId_thenReturnEmptyList() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        List<Driver> drivers = DriverDao.findByTransportCompanyId(company.getId());

        assertNotNull(drivers);
        assertTrue(drivers.isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenFindByTransportCompanyId_thenReturnEmptyList() {
        List<Driver> drivers = DriverDao.findByTransportCompanyId(999L);

        assertNotNull(drivers);
        assertTrue(drivers.isEmpty());
    }

    @Test
    public void givenDriverWithMultipleQualifications_whenFindByTransportCompanyId_thenDriverIsReturnedOnlyOnce() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> qualificationIds = Set.of(
                categoryB.getId(), categoryC.getId(), hazmat.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), qualificationIds);

        List<Driver> drivers = DriverDao.findByTransportCompanyId(company.getId());

        assertEquals(1, drivers.size());

        Driver foundDriver = drivers.get(0);

        assertEquals(driver.getId(), foundDriver.getId());
        assertEquals(company.getId(), foundDriver.getTransportCompany().getId());
        assertTrue(Hibernate.isInitialized(foundDriver.getQualifications()));
        assertEquals(3, foundDriver.getQualifications().size());

        Set<Long> actualQualificationIds = new HashSet<>();

        for (Qualification qualification : foundDriver.getQualifications()) {
            actualQualificationIds.add(qualification.getId());
        }

        assertEquals(qualificationIds, actualQualificationIds);
    }

    @Test
    public void givenExistingDriver_whenUpdate_thenDetailsChangeAndIdAndCompanyArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> qualificationIds = Set.of(category.getId());

        Driver original = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), qualificationIds);

        Driver changes = new Driver();
        changes.setFirstName("Petar");
        changes.setLastName("Petrov");
        changes.setPhoneNumber("+359888654321");
        changes.setSalary(new BigDecimal("3200.00"));

        DriverDao.update(original.getId(), qualificationIds, changes);

        Driver updated = DriverDao.findById(original.getId());

        assertNotNull(updated);
        assertEquals(original.getId(), updated.getId());
        assertEquals(company.getId(), updated.getTransportCompany().getId());
        assertEquals("Petar", updated.getFirstName());
        assertEquals("Petrov", updated.getLastName());
        assertEquals("+359888654321", updated.getPhoneNumber());
        assertEquals(new BigDecimal("3200.00"), updated.getSalary());
    }

    // TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    @Test
    public void givenChangedQualificationIds_whenUpdate_thenOneIsAddedOneRemovedAndOneKept() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification heavyCargo = testDataFactory.persistQualification("HEAVY_CARGO");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456", new BigDecimal("2500.50"),
                company.getId(), Set.of(category.getId(), hazmat.getId()));

        Set<Long> requestedIds = Set.of(category.getId(), heavyCargo.getId());

        DriverDao.update(driver.getId(), requestedIds, driver);

        Driver updated = DriverDao.findById(driver.getId());

        assertNotNull(updated);

        Set<Long> actualIds = updated.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(requestedIds, actualIds);

        try (Session session = sessionFactory.openSession()) {
            assertNotNull(session.find(Qualification.class, hazmat.getId()));
        }
    }

    @Test
    public void givenNonExistingDriverId_whenUpdate_thenIllegalArgumentException() {
        long driverId = 999L;

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> qualificationIds = Set.of(category.getId());

        Driver changes = new Driver();
        changes.setFirstName("Petar");
        changes.setLastName("Petrov");
        changes.setPhoneNumber("+359888654321");
        changes.setSalary(new BigDecimal("3200.00"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.update(driverId, qualificationIds, changes)
        );

        assertEquals("Driver with id " + driverId + " does not exist!",
                exception.getMessage());

        assertTrue(DriverDao.findAll().isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    public void givenNullOrEmptyQualificationIds_whenUpdate_thenOriginalDataIsPreserved(
            Set<Long> qualificationIds) {

        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver original = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        Driver changes = new Driver();
        changes.setFirstName("Petar");
        changes.setLastName("Petrov");
        changes.setPhoneNumber("+359888654321");
        changes.setSalary(new BigDecimal("3200.00"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.update(original.getId(), qualificationIds, changes)
        );

        assertEquals("Driver must have at least one qualification!",
                exception.getMessage());

        Driver saved = DriverDao.findById(original.getId());

        assertNotNull(saved);
        assertEquals(original.getId(), saved.getId());
        assertEquals(original.getFirstName(), saved.getFirstName());
        assertEquals(original.getLastName(), saved.getLastName());
        assertEquals(original.getPhoneNumber(), saved.getPhoneNumber());
        assertEquals(original.getSalary(), saved.getSalary());
        assertEquals(company.getId(), saved.getTransportCompany().getId());

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    @Test
    public void givenExistingAndMissingQualificationIds_whenUpdate_thenOriginalDataIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver original = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        Qualification categoryD = testDataFactory.persistQualification("CATEGORY_D");

        long missingId = categoryD.getId() + 1;

        Set<Long> requestedIds = Set.of(categoryD.getId(), missingId);

        Driver changes = new Driver();
        changes.setFirstName("Petar");
        changes.setLastName("Petrov");
        changes.setPhoneNumber("+359888654321");
        changes.setSalary(new BigDecimal("3200.00"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.update(original.getId(), requestedIds, changes)
        );

        assertEquals("Unknown qualification IDs: [" + missingId + "]",
                exception.getMessage());

        Driver saved = DriverDao.findById(original.getId());

        assertNotNull(saved);
        assertEquals(original.getId(), saved.getId());
        assertEquals(original.getFirstName(), saved.getFirstName());
        assertEquals(original.getLastName(), saved.getLastName());
        assertEquals(original.getPhoneNumber(), saved.getPhoneNumber());
        assertEquals(original.getSalary(), saved.getSalary());
        assertEquals(company.getId(), saved.getTransportCompany().getId());

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    @Test
    public void givenDuplicatePhoneNumber_whenUpdate_thenOriginalDataAndQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver original = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        Qualification categoryD = testDataFactory.persistQualification("CATEGORY_D");

        Set<Long> requestedIds = Set.of(categoryD.getId());

        Driver other = testDataFactory.persistDriver(
                "Georgi", "Georgiev", "+359888654321",
                new BigDecimal("2800.00"), company.getId(), requestedIds);

        Driver changes = new Driver();
        changes.setFirstName("Petar");
        changes.setLastName("Petrov");
        changes.setPhoneNumber(other.getPhoneNumber());
        changes.setSalary(new BigDecimal("3200.00"));

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> DriverDao.update(original.getId(), requestedIds, changes)
        );

        assertEquals("23505", exception.getSQLState());

        Driver saved = DriverDao.findById(original.getId());

        assertNotNull(saved);
        assertEquals(original.getId(), saved.getId());
        assertEquals(original.getFirstName(), saved.getFirstName());
        assertEquals(original.getLastName(), saved.getLastName());
        assertEquals(original.getPhoneNumber(), saved.getPhoneNumber());
        assertEquals(original.getSalary(), saved.getSalary());
        assertEquals(company.getId(), saved.getTransportCompany().getId());

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    @Test
    public void givenOnlySalaryChanged_whenUpdate_thenOtherDriverDataIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver original = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        BigDecimal newSalary = new BigDecimal("3200.00");

        Driver changes = new Driver();
        changes.setFirstName(original.getFirstName());
        changes.setLastName(original.getLastName());
        changes.setPhoneNumber(original.getPhoneNumber());
        changes.setSalary(newSalary);

        DriverDao.update(original.getId(), originalIds, changes);

        Driver saved = DriverDao.findById(original.getId());

        assertNotNull(saved);
        assertEquals(original.getId(), saved.getId());
        assertEquals(original.getFirstName(), saved.getFirstName());
        assertEquals(original.getLastName(), saved.getLastName());
        assertEquals(original.getPhoneNumber(), saved.getPhoneNumber());
        assertEquals(newSalary, saved.getSalary());
        assertEquals(company.getId(), saved.getTransportCompany().getId());

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    @Test
    public void givenAdditionalQualifications_whenUpdate_thenExistingAndNewQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification flammable = testDataFactory.persistQualification("FLAMMABLE");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId(), categoryC.getId()));

        Set<Long> updatedQualificationIds = Set.of(
                categoryB.getId(),
                categoryC.getId(),
                hazmat.getId(),
                flammable.getId());

        DriverDao.update(driver.getId(), updatedQualificationIds, driver);

        try (Session session = sessionFactory.openSession()) {
            Set<Long> actualQualificationIds = new HashSet<>(
                    session.createNativeQuery(
                                    "SELECT qualification_id " +
                                            "FROM driver_has_qualification " +
                                            "WHERE driver_person_id = :id",
                                    Long.class)
                            .setParameter("id", driver.getId())
                            .getResultList()
            );

            assertEquals(4, actualQualificationIds.size());
            assertEquals(updatedQualificationIds, actualQualificationIds);
        }
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict qualification removal during driver updates.
    @Test
    public void givenFewerQualifications_whenUpdate_thenOnlyRequestedQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification flammable = testDataFactory.persistQualification("FLAMMABLE");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), categoryC.getId(),
                        hazmat.getId(), flammable.getId()));

        Set<Long> updatedQualificationIds = Set.of(
                categoryB.getId(), categoryC.getId());

        DriverDao.update(driver.getId(), updatedQualificationIds, driver);

        try (Session session = sessionFactory.openSession()) {
            Set<Long> actualQualificationIds = new HashSet<>(
                    session.createNativeQuery(
                                    "SELECT qualification_id " +
                                            "FROM driver_has_qualification " +
                                            "WHERE driver_person_id = :id",
                                    Long.class)
                            .setParameter("id", driver.getId())
                            .getResultList()
            );

            assertEquals(2, actualQualificationIds.size());
            assertEquals(updatedQualificationIds, actualQualificationIds);

            assertNotNull(session.find(Qualification.class, hazmat.getId()));
            assertNotNull(session.find(Qualification.class, flammable.getId()));
        }
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict the complete replacement of driver qualifications.
    @Test
    public void givenCompletelyDifferentQualifications_whenUpdate_thenAllQualificationsAreReplaced() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification heavyCargo = testDataFactory.persistQualification("HEAVY_CARGO");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), hazmat.getId()));

        Set<Long> updatedQualificationIds = Set.of(
                categoryC.getId(), heavyCargo.getId());

        DriverDao.update(driver.getId(), updatedQualificationIds, driver);

        try (Session session = sessionFactory.openSession()) {
            Set<Long> actualQualificationIds = new HashSet<>(
                    session.createNativeQuery(
                                    "SELECT qualification_id " +
                                            "FROM driver_has_qualification " +
                                            "WHERE driver_person_id = :id",
                                    Long.class)
                            .setParameter("id", driver.getId())
                            .getResultList()
            );

            assertEquals(2, actualQualificationIds.size());
            assertEquals(updatedQualificationIds, actualQualificationIds);

            assertNotNull(session.find(Qualification.class, categoryB.getId()));
            assertNotNull(session.find(Qualification.class, hazmat.getId()));
        }
    }

    // TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    @Test
    public void givenDriverWithExistingTrip_whenUpdate_thenTripAssociationIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        VehicleType truck = testDataFactory.persistVehicleType(
                "TRUCK", category.getId());

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), truck.getId());

        Set<Long> qualificationIds = Set.of(category.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), qualificationIds);

        Trip trip = testDataFactory.persistTrip(
                company.getId(), driver.getId(), vehicle.getId());

        driver.setPhoneNumber("+359888654321");
        driver.setSalary(new BigDecimal("3200.00"));

        DriverDao.update(driver.getId(), qualificationIds, driver);

        try (Session session = sessionFactory.openSession()) {
            Trip savedTrip = session.find(Trip.class, trip.getId());

            assertNotNull(savedTrip);

            Driver savedDriver = savedTrip.getDriver();

            assertNotNull(savedDriver);
            assertEquals(driver.getId(), savedDriver.getId());
            assertEquals("+359888654321", savedDriver.getPhoneNumber());
            assertEquals(new BigDecimal("3200.00"), savedDriver.getSalary());
        }
    }

    @Test
    public void givenDriverWithQualifications_whenAddQualificationToDriver_thenAllThreeAreSaved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification heavyCargo = testDataFactory.persistQualification("HEAVY_CARGO");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456", new BigDecimal("2500.50"),
                company.getId(), Set.of(category.getId(), hazmat.getId()));

        DriverDao.addQualificationToDriver(driver.getId(), heavyCargo.getId());

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(Set.of(category.getId(), hazmat.getId(), heavyCargo.getId()),
                savedIds);
    }

    @Test
    public void givenNonExistingDriverId_whenAddQualificationToDriver_thenIllegalArgumentException() {
        long driverId = 999L;

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.addQualificationToDriver(driverId, category.getId())
        );

        assertEquals("Driver with id " + driverId + " does not exist!",
                exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver_has_qualification", Long.class)
                    .getSingleResult());
        }
    }

    @Test
    public void givenNonExistingQualificationId_whenAddQualificationToDriver_thenOriginalQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        long missingId = hazmat.getId() + 1;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.addQualificationToDriver(driver.getId(), missingId)
        );

        assertEquals("Qualification with id " + missingId + " does not exist!",
                exception.getMessage());

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    @Test
    public void givenAlreadyAssignedQualification_whenAddQualificationToDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), Set.of(category.getId()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.addQualificationToDriver(driver.getId(), category.getId())
        );

        assertEquals("Driver with id " + driver.getId() +
                        " already has qualification with id " + category.getId() + "!",
                exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            List<Long> savedIds = session.createNativeQuery(
                            "SELECT qualification_id FROM driver_has_qualification " +
                                    "WHERE driver_person_id = :driverId", Long.class)
                    .setParameter("driverId", driver.getId())
                    .getResultList();

            assertEquals(List.of(category.getId()), savedIds);
        }
    }

    // TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    @Test
    public void givenThreeQualifications_whenRemoveQualificationFromDriver_thenOtherQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification heavyCargo = testDataFactory.persistQualification("HEAVY_CARGO");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456", new BigDecimal("2500.50"),
                company.getId(), Set.of(category.getId(), hazmat.getId(), heavyCargo.getId()));

        DriverDao.removeQualificationFromDriver(driver.getId(), hazmat.getId());

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        Set<Long> remainingIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(Set.of(category.getId(), heavyCargo.getId()), remainingIds);

        try (Session session = sessionFactory.openSession()) {
            assertNotNull(session.find(Qualification.class, hazmat.getId()));
        }
    }

    // TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    @Test
    public void givenNonExistingDriverId_whenRemoveQualificationFromDriver_thenIllegalArgumentException() {
        long driverId = 999L;

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.removeQualificationFromDriver(driverId, category.getId())
        );

        assertEquals("Driver with id " + driverId + " does not exist!",
                exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            assertNotNull(session.find(Qualification.class, category.getId()));
        }
    }

    // TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    @Test
    public void givenNonExistingQualificationId_whenRemoveQualificationFromDriver_thenOriginalQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        long missingId = hazmat.getId() + 1;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.removeQualificationFromDriver(driver.getId(), missingId)
        );

        assertEquals("Qualification with id " + missingId + " does not exist!",
                exception.getMessage());

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    // TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    @Test
    public void givenUnassignedQualification_whenRemoveQualificationFromDriver_thenOriginalQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> originalIds = Set.of(category.getId(), hazmat.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), originalIds);

        Qualification heavyCargo = testDataFactory.persistQualification("HEAVY_CARGO");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.removeQualificationFromDriver(driver.getId(), heavyCargo.getId())
        );

        assertEquals("Driver with id " + driver.getId() +
                        " does not have qualification with id " + heavyCargo.getId() + "!",
                exception.getMessage());

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        Set<Long> savedIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(originalIds, savedIds);
    }

    // TODO: Confirm with the lecturer how to handle removal of the last driving category.
    @Test
    public void givenOnlyOneQualification_whenRemoveQualificationFromDriver_thenValidationFailsAndLinkIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"), company.getId(), Set.of(category.getId()));

        var exception = assertThrows(
                jakarta.validation.ConstraintViolationException.class,
                () -> DriverDao.removeQualificationFromDriver(driver.getId(), category.getId())
        );

        assertTrue(exception.getConstraintViolations().stream().anyMatch(violation ->
                "qualifications".equals(violation.getPropertyPath().toString()) &&
                        "Driver must have at least one qualification!".equals(violation.getMessage())));

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        assertEquals(Set.of(category.getId()), saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet()));
    }

    // TODO: Confirm with the lecturer whether a driver may retain only additional qualifications.
    @Test
    public void givenDriverWithAdditionalQualification_whenRemoveLastDrivingCategory_thenOnlyAdditionalQualificationRemains() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456", new BigDecimal("2500.50"),
                company.getId(), Set.of(category.getId(), hazmat.getId()));

        DriverDao.removeQualificationFromDriver(driver.getId(), category.getId());

        Driver saved = DriverDao.findById(driver.getId());

        assertNotNull(saved);

        Set<Long> remainingIds = saved.getQualifications().stream()
                .map(Qualification::getId)
                .collect(Collectors.toSet());

        assertEquals(Set.of(hazmat.getId()), remainingIds);
    }

    // TODO: Confirm with the lecturer whether drivers without trips
// should be physically deleted.
    @Test
    public void givenDriverWithoutTrips_whenDeleteById_thenDriverAndQualificationLinksAreDeleted() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(category.getId(), hazmat.getId()));

        long driverId = driver.getId();

        DriverDao.deleteById(driverId);

        try (Session session = sessionFactory.openSession()) {
            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM person WHERE id = :id",
                            Long.class)
                    .setParameter("id", driverId)
                    .getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver WHERE person_id = :id",
                            Long.class)
                    .setParameter("id", driverId)
                    .getSingleResult());

            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver_has_qualification " +
                                    "WHERE driver_person_id = :id",
                            Long.class)
                    .setParameter("id", driverId)
                    .getSingleResult());

            assertNotNull(session.find(TransportCompany.class, company.getId()));
            assertNotNull(session.find(Qualification.class, category.getId()));
            assertNotNull(session.find(Qualification.class, hazmat.getId()));
        }
    }

    // TODO: Review this test after confirming the driver deletion
// strategy with the lecturer.
    @Test
    public void givenNonExistingDriverId_whenDeleteById_thenIllegalArgumentException() {
        long nonExistingDriverId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DriverDao.deleteById(nonExistingDriverId)
        );

        assertEquals(
                "Driver with id " + nonExistingDriverId + " does not exist!",
                exception.getMessage()
        );
    }

    // TODO: Confirm with the lecturer how to handle the deletion
// of drivers with existing trips.
    @Test
    public void givenDriverWithExistingTrip_whenDeleteById_thenTransactionIsRolledBack() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "TRUCK", category.getId());

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CB1234AB", company.getId(), vehicleType.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(category.getId(), hazmat.getId()));

        Trip trip = testDataFactory.persistTrip(
                company.getId(), driver.getId(), vehicle.getId());

        long driverId = driver.getId();

        assertThrows(PersistenceException.class,
                () -> DriverDao.deleteById(driverId));

        try (Session session = sessionFactory.openSession()) {
            assertEquals(1L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM person WHERE id = :id",
                            Long.class)
                    .setParameter("id", driverId)
                    .getSingleResult());

            assertEquals(1L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver WHERE person_id = :id",
                            Long.class)
                    .setParameter("id", driverId)
                    .getSingleResult());

            Set<Long> qualificationIds = new HashSet<>(
                    session.createNativeQuery(
                                    "SELECT qualification_id " +
                                            "FROM driver_has_qualification " +
                                            "WHERE driver_person_id = :id",
                                    Long.class)
                            .setParameter("id", driverId)
                            .getResultList()
            );

            assertEquals(
                    Set.of(category.getId(), hazmat.getId()),
                    qualificationIds
            );

            Trip existingTrip = session.find(Trip.class, trip.getId());

            assertNotNull(existingTrip);
            assertEquals(driverId, existingTrip.getDriver().getId());
        }
    }

    // TODO: Review this test after confirming the driver deletion
// strategy with the lecturer.
    @Test
    public void givenTwoDriversWithSharedQualifications_whenDeleteById_thenOtherDriverAndQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification category = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> qualificationIds = Set.of(category.getId(), hazmat.getId());

        Driver firstDriver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), qualificationIds);

        Driver secondDriver = testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321",
                new BigDecimal("2800.00"),
                company.getId(), qualificationIds);

        DriverDao.deleteById(firstDriver.getId());

        try (Session session = sessionFactory.openSession()) {
            assertNull(session.find(Driver.class, firstDriver.getId()));

            assertNotNull(session.find(Driver.class, secondDriver.getId()));

            assertNotNull(session.find(Qualification.class, category.getId()));
            assertNotNull(session.find(Qualification.class, hazmat.getId()));

            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver_has_qualification " +
                                    "WHERE driver_person_id = :id",
                            Long.class)
                    .setParameter("id", firstDriver.getId())
                    .getSingleResult());

            Set<Long> remainingQualificationIds = new HashSet<>(
                    session.createNativeQuery(
                                    "SELECT qualification_id " +
                                            "FROM driver_has_qualification " +
                                            "WHERE driver_person_id = :id",
                                    Long.class)
                            .setParameter("id", secondDriver.getId())
                            .getResultList()
            );

            assertEquals(qualificationIds, remainingQualificationIds);
        }
    }


}