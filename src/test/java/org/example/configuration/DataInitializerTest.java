package org.example.configuration;

import org.example.entity.Qualification;
import org.example.entity.VehicleType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DataInitializerTest extends BaseIntegrationTest {

    private DataInitializer dataInitializer;

    @BeforeEach
    void setUpDataInitializer() {
        dataInitializer = new DataInitializer(sessionFactory);
    }

    @Test
    public void givenEmptyDatabase_whenInitialize_thenAllQualificationsArePersisted() {
        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            List<String> qualificationNames = session.createQuery(
                            "SELECT q.name FROM Qualification q", String.class)
                    .getResultList();

            Set<String> expectedQualificationNames = Set.of(
                    "CATEGORY_B",
                    "CATEGORY_C1",
                    "CATEGORY_C",
                    "CATEGORY_CE",
                    "CATEGORY_D1",
                    "CATEGORY_D",
                    "CATEGORY_DE",
                    "HAZMAT",
                    "FLAMMABLE",
                    "HEAVY_CARGO",
                    "PASSENGERS_OVER_12",
                    "OVERSIZED_CARGO",
                    "TANKER_TRANSPORT"
            );

            assertEquals(13, qualificationNames.size());
            assertEquals(expectedQualificationNames, new HashSet<>(qualificationNames));
        }
    }

    @Test
    public void givenEmptyDatabase_whenInitialize_thenAllVehicleTypesArePersisted() {
        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            List<String> vehicleTypeNames = session.createQuery(
                            "SELECT vt.name FROM VehicleType vt", String.class)
                    .getResultList();

            Set<String> expectedVehicleTypeNames = Set.of(
                    "CAR",
                    "VAN",
                    "LIGHT_TRUCK",
                    "TRUCK",
                    "SEMI_TRUCK",
                    "CISTERN",
                    "SEMI_TRAILER_TANKER",
                    "MINIBUS",
                    "BUS",
                    "BUS_WITH_TRAILER"
            );

            assertEquals(10, vehicleTypeNames.size());
            assertEquals(expectedVehicleTypeNames, new HashSet<>(vehicleTypeNames));
        }
    }

    @Test
    public void givenEmptyDatabase_whenInitialize_thenVehicleTypesHaveCorrectQualifications() {
        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            List<Object[]> results = session.createQuery(
                            "SELECT vt.name, q.name " +
                                    "FROM VehicleType vt " +
                                    "JOIN vt.qualification q", Object[].class)
                    .getResultList();

            Map<String, String> actualQualifications = new HashMap<>();

            for (Object[] result : results) {
                String vehicleTypeName = (String) result[0];
                String qualificationName = (String) result[1];

                actualQualifications.put(vehicleTypeName, qualificationName);
            }

            Map<String, String> expectedQualifications = Map.ofEntries(
                    Map.entry("CAR", "CATEGORY_B"),
                    Map.entry("VAN", "CATEGORY_B"),
                    Map.entry("LIGHT_TRUCK", "CATEGORY_C1"),
                    Map.entry("TRUCK", "CATEGORY_C"),
                    Map.entry("SEMI_TRUCK", "CATEGORY_CE"),
                    Map.entry("CISTERN", "CATEGORY_C"),
                    Map.entry("SEMI_TRAILER_TANKER", "CATEGORY_CE"),
                    Map.entry("MINIBUS", "CATEGORY_D1"),
                    Map.entry("BUS", "CATEGORY_D"),
                    Map.entry("BUS_WITH_TRAILER", "CATEGORY_DE")
            );

            assertEquals(10, results.size());
            assertEquals(expectedQualifications, actualQualifications);
        }
    }

    @Test
    public void givenInitializedDatabase_whenInitializeAgain_thenNoDuplicateRecords() {
        dataInitializer.initialize();

        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            Long qualificationCount = session.createQuery(
                            "SELECT COUNT(q) FROM Qualification q", Long.class)
                    .getSingleResult();

            Long vehicleTypeCount = session.createQuery(
                            "SELECT COUNT(vt) FROM VehicleType vt", Long.class)
                    .getSingleResult();

            assertEquals(13L, qualificationCount);
            assertEquals(10L, vehicleTypeCount);
        }
    }

    @Test
    public void givenPartiallyPopulatedQualifications_whenInitialize_thenOnlyMissingQualificationsAreAdded() {
        Qualification firstQualification = new Qualification();
        firstQualification.setName("CATEGORY_B");

        Qualification secondQualification = new Qualification();
        secondQualification.setName("HAZMAT");

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(firstQualification);
            session.persist(secondQualification);

            transaction.commit();
        }

        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            Long qualificationCount = session.createQuery(
                            "SELECT COUNT(q) FROM Qualification q", Long.class)
                    .getSingleResult();

            assertEquals(13L, qualificationCount);

            Qualification firstQualificationFound = session.find(
                    Qualification.class, firstQualification.getId());

            Qualification secondQualificationFound = session.find(
                    Qualification.class, secondQualification.getId());

            assertNotNull(firstQualificationFound);
            assertNotNull(secondQualificationFound);

            assertEquals("CATEGORY_B", firstQualificationFound.getName());
            assertEquals("HAZMAT", secondQualificationFound.getName());
        }
    }

    @Test
    public void givenPartiallyPopulatedVehicleTypes_whenInitialize_thenOnlyMissingVehicleTypesAreAdded() {
        Qualification firstQualification = new Qualification();
        firstQualification.setName("CATEGORY_B");

        Qualification secondQualification = new Qualification();
        secondQualification.setName("CATEGORY_C");

        VehicleType firstVehicleType = new VehicleType();
        firstVehicleType.setName("CAR");
        firstVehicleType.setQualification(firstQualification);
        firstVehicleType.setMaxLoadCapacity(new BigDecimal("500.00"));
        firstVehicleType.setMaxPassengerCapacity(8);

        VehicleType secondVehicleType = new VehicleType();
        secondVehicleType.setName("TRUCK");
        secondVehicleType.setQualification(secondQualification);
        secondVehicleType.setMaxLoadCapacity(new BigDecimal("20000.00"));
        secondVehicleType.setMaxPassengerCapacity(2);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(firstQualification);
            session.persist(secondQualification);
            session.persist(firstVehicleType);
            session.persist(secondVehicleType);

            transaction.commit();
        }

        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            Long vehicleTypeCount = session.createQuery(
                            "SELECT COUNT(vt) FROM VehicleType vt", Long.class)
                    .getSingleResult();

            assertEquals(10L, vehicleTypeCount);

            VehicleType firstVehicleTypeFound = session.find(
                    VehicleType.class, firstVehicleType.getId());

            VehicleType secondVehicleTypeFound = session.find(
                    VehicleType.class, secondVehicleType.getId());

            assertNotNull(firstVehicleTypeFound);
            assertNotNull(secondVehicleTypeFound);

            assertEquals("CAR", firstVehicleTypeFound.getName());
            assertEquals("TRUCK", secondVehicleTypeFound.getName());

            assertEquals(firstQualification.getId(),
                    firstVehicleTypeFound.getQualification().getId());
            assertEquals(secondQualification.getId(),
                    secondVehicleTypeFound.getQualification().getId());

            assertEquals(new BigDecimal("500.00"),
                    firstVehicleTypeFound.getMaxLoadCapacity());
            assertEquals(8, firstVehicleTypeFound.getMaxPassengerCapacity());

            assertEquals(new BigDecimal("20000.00"),
                    secondVehicleTypeFound.getMaxLoadCapacity());
            assertEquals(2, secondVehicleTypeFound.getMaxPassengerCapacity());
        }
    }

    @Test
    public void givenEmptyDatabase_whenInitialize_thenVehicleTypesHaveCorrectMaxCapacities() {
        record Capacity(BigDecimal loadCapacity, Integer passengerCapacity) {
        }

        Map<String, Capacity> expected = Map.ofEntries(
                Map.entry("CAR", new Capacity(new BigDecimal("500.00"), 8)),
                Map.entry("VAN", new Capacity(new BigDecimal("1500.00"), 8)),
                Map.entry("LIGHT_TRUCK", new Capacity(new BigDecimal("4000.00"), 2)),
                Map.entry("TRUCK", new Capacity(new BigDecimal("20000.00"), 2)),
                Map.entry("SEMI_TRUCK", new Capacity(new BigDecimal("25000.00"), 2)),
                Map.entry("CISTERN", new Capacity(new BigDecimal("20000.00"), 2)),
                Map.entry("SEMI_TRAILER_TANKER", new Capacity(new BigDecimal("25000.00"), 2)),
                Map.entry("MINIBUS", new Capacity(new BigDecimal("1000.00"), 16)),
                Map.entry("BUS", new Capacity(new BigDecimal("3000.00"), 80)),
                Map.entry("BUS_WITH_TRAILER", new Capacity(new BigDecimal("8000.00"), 80))
        );

        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            List<VehicleType> vehicleTypes = session.createQuery(
                            "FROM VehicleType", VehicleType.class)
                    .getResultList();

            assertEquals(10, vehicleTypes.size());

            Map<String, Capacity> actual = new HashMap<>();

            for (VehicleType vehicleType : vehicleTypes) {
                actual.put(vehicleType.getName(), new Capacity(
                        vehicleType.getMaxLoadCapacity(),
                        vehicleType.getMaxPassengerCapacity()));
            }

            assertEquals(expected, actual);
        }
    }

    @Test
    public void givenExistingVehicleTypeWithDifferentCapacities_whenInitialize_thenCapacitiesAreUpdated() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("300.00"), 4);

        dataInitializer.initialize();

        try (Session session = sessionFactory.openSession()) {
            VehicleType updatedVehicleType =
                    session.find(VehicleType.class, vehicleType.getId());

            assertNotNull(updatedVehicleType);
            assertEquals(vehicleType.getId(), updatedVehicleType.getId());
            assertEquals("CAR", updatedVehicleType.getName());
            assertEquals(categoryB.getId(), updatedVehicleType.getQualification().getId());
            assertEquals(new BigDecimal("500.00"), updatedVehicleType.getMaxLoadCapacity());
            assertEquals(8, updatedVehicleType.getMaxPassengerCapacity());
        }
    }
}