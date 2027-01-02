package org.example.configuration;

import lombok.RequiredArgsConstructor;
import org.example.entity.Qualification;
import org.example.entity.VehicleType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.example.constants.QualificationConstants;
import java.util.*;
import java.math.BigDecimal;

@RequiredArgsConstructor
public class DataInitializer {

    private final SessionFactory sessionFactory;

    public void initialize() {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                initializeQualifications(session);
                initializeVehicleTypes(session);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    private void initializeQualifications(Session session) {
        Set<String> qualificationNames =
                new HashSet<>(QualificationConstants.DRIVING_CATEGORIES);

        qualificationNames.addAll(QualificationConstants.ADDITIONAL_QUALIFICATIONS);

        Set<String> existingQualificationNames = new HashSet<>(
                session.createQuery(
                                "SELECT q.name FROM Qualification q", String.class)
                        .getResultList()
        );

        for (String name : qualificationNames) {
            if (!existingQualificationNames.contains(name)) {
                Qualification qualification = new Qualification();
                qualification.setName(name);

                session.persist(qualification);
            }
        }
    }

    private void initializeVehicleTypes(Session session) {
        record VehicleTypeData(
                String qualificationName,
                BigDecimal maxLoadCapacity,
                Integer maxPassengerCapacity) {
        }

        Map<String, VehicleTypeData> vehicleTypes = Map.ofEntries(
                Map.entry("CAR", new VehicleTypeData(
                        "CATEGORY_B", new BigDecimal("500.00"), 8)),
                Map.entry("VAN", new VehicleTypeData(
                        "CATEGORY_B", new BigDecimal("1500.00"), 8)),
                Map.entry("LIGHT_TRUCK", new VehicleTypeData(
                        "CATEGORY_C1", new BigDecimal("4000.00"), 2)),
                Map.entry("TRUCK", new VehicleTypeData(
                        "CATEGORY_C", new BigDecimal("20000.00"), 2)),
                Map.entry("SEMI_TRUCK", new VehicleTypeData(
                        "CATEGORY_CE", new BigDecimal("25000.00"), 2)),
                Map.entry("CISTERN", new VehicleTypeData(
                        "CATEGORY_C", new BigDecimal("20000.00"), 2)),
                Map.entry("SEMI_TRAILER_TANKER", new VehicleTypeData(
                        "CATEGORY_CE", new BigDecimal("25000.00"), 2)),
                Map.entry("MINIBUS", new VehicleTypeData(
                        "CATEGORY_D1", new BigDecimal("1000.00"), 16)),
                Map.entry("BUS", new VehicleTypeData(
                        "CATEGORY_D", new BigDecimal("3000.00"), 80)),
                Map.entry("BUS_WITH_TRAILER", new VehicleTypeData(
                        "CATEGORY_DE", new BigDecimal("8000.00"), 80))
        );

        List<Qualification> qualifications = session.createQuery(
                        "FROM Qualification", Qualification.class)
                .getResultList();

        Map<String, Qualification> qualificationsByName = new HashMap<>();

        for (Qualification qualification : qualifications) {
            qualificationsByName.put(qualification.getName(), qualification);
        }

        List<VehicleType> existingVehicleTypes = session.createQuery(
                        "FROM VehicleType", VehicleType.class)
                .getResultList();

        Map<String, VehicleType> vehicleTypesByName = new HashMap<>();

        for (VehicleType vehicleType : existingVehicleTypes) {
            vehicleTypesByName.put(vehicleType.getName(), vehicleType);
        }

        for (Map.Entry<String, VehicleTypeData> entry : vehicleTypes.entrySet()) {
            String vehicleTypeName = entry.getKey();
            VehicleTypeData data = entry.getValue();

            VehicleType vehicleType = vehicleTypesByName.get(vehicleTypeName);

            if (vehicleType == null) {
                Qualification qualification =
                        qualificationsByName.get(data.qualificationName());

                if (qualification == null) {
                    throw new IllegalStateException(
                            "Qualification " + data.qualificationName() + " does not exist!");
                }

                vehicleType = new VehicleType();
                vehicleType.setName(vehicleTypeName);
                vehicleType.setQualification(qualification);
                vehicleType.setMaxLoadCapacity(data.maxLoadCapacity());
                vehicleType.setMaxPassengerCapacity(data.maxPassengerCapacity());

                session.persist(vehicleType);
            } else {
                vehicleType.setMaxLoadCapacity(data.maxLoadCapacity());
                vehicleType.setMaxPassengerCapacity(data.maxPassengerCapacity());
            }
        }
    }
}