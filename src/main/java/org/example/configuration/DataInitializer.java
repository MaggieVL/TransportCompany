package org.example.configuration;

import lombok.RequiredArgsConstructor;
import org.example.entity.Qualification;
import org.example.entity.VehicleType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.*;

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
        List<String> qualificationNames = List.of(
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
        Map<String, String> vehicleTypes = Map.ofEntries(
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

        List<Qualification> qualifications = session.createQuery(
                        "FROM Qualification", Qualification.class)
                .getResultList();

        Map<String, Qualification> qualificationsByName = new HashMap<>();

        for (Qualification qualification : qualifications) {
            qualificationsByName.put(qualification.getName(), qualification);
        }

        Set<String> existingVehicleTypeNames = new HashSet<>(
                session.createQuery(
                                "SELECT vt.name FROM VehicleType vt", String.class)
                        .getResultList()
        );

        for (Map.Entry<String, String> entry : vehicleTypes.entrySet()) {
            String vehicleTypeName = entry.getKey();
            String qualificationName = entry.getValue();

            if (!existingVehicleTypeNames.contains(vehicleTypeName)) {
                Qualification qualification =
                        qualificationsByName.get(qualificationName);

                if (qualification == null) {
                    throw new IllegalStateException(
                            "Qualification " + qualificationName + " does not exist!");
                }

                VehicleType vehicleType = new VehicleType();
                vehicleType.setName(vehicleTypeName);
                vehicleType.setQualification(qualification);

                session.persist(vehicleType);
            }
        }
    }
}