package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Driver;
import org.example.entity.Qualification;
import org.example.entity.TransportCompany;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DriverDao {

    private static final String DRIVER_FETCH_QUERY =
            "SELECT d FROM Driver d " +
                    "JOIN FETCH d.transportCompany " +
                    "LEFT JOIN FETCH d.qualifications";

    public static void save(long transportCompanyId,
                            Set<Long> qualificationIds,
                            Driver driver) {

        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany company =
                        session.find(TransportCompany.class, transportCompanyId);

                if (company == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                Set<Qualification> qualifications =
                        findQualificationsByIds(session, qualificationIds);

                driver.setTransportCompany(company);

                for (Qualification qualification : qualifications) {
                    driver.addQualification(qualification);
                }

                session.persist(driver);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public static Driver findById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            DRIVER_FETCH_QUERY + " WHERE d.id = :id",
                            Driver.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    public static List<Driver> findAll() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(DRIVER_FETCH_QUERY, Driver.class)
                    .getResultList();
        }
    }

    public static List<Driver> findByTransportCompanyId(long transportCompanyId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            DRIVER_FETCH_QUERY + " WHERE d.transportCompany.id = :transportCompanyId",
                            Driver.class)
                    .setParameter("transportCompanyId", transportCompanyId)
                    .getResultList();
        }
    }

    // Updates driver details and qualifications while preserving the employer and trips.
// TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    public static void update(long id, Set<Long> qualificationIds, Driver driver) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Driver existingDriver = session.find(Driver.class, id);

                if (existingDriver == null) {
                    throw new IllegalArgumentException(
                            "Driver with id " + id + " does not exist!");
                }

                Set<Qualification> requested =
                        findQualificationsByIds(session, qualificationIds);

                Set<Qualification> current = existingDriver.getQualifications();

                Set<Qualification> toRemove = new HashSet<>(current);
                toRemove.removeAll(requested);

                existingDriver.setFirstName(driver.getFirstName());
                existingDriver.setLastName(driver.getLastName());
                existingDriver.setPhoneNumber(driver.getPhoneNumber());
                existingDriver.setSalary(driver.getSalary());

                for (Qualification qualification : requested) {
                    if (!current.contains(qualification)) {
                        existingDriver.addQualification(qualification);
                    }
                }

                for (Qualification qualification : toRemove) {
                    existingDriver.removeQualification(qualification);
                }

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public static void addQualificationToDriver(long driverId, long qualificationId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Driver driver = session.find(Driver.class, driverId);

                if (driver == null) {
                    throw new IllegalArgumentException(
                            "Driver with id " + driverId + " does not exist!");
                }

                Qualification qualification =
                        session.find(Qualification.class, qualificationId);

                if (qualification == null) {
                    throw new IllegalArgumentException(
                            "Qualification with id " + qualificationId + " does not exist!");
                }

                if (driver.getQualifications().contains(qualification)) {
                    throw new IllegalArgumentException(
                            "Driver with id " + driverId +
                                    " already has qualification with id " +
                                    qualificationId + "!");
                }

                driver.addQualification(qualification);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    // Removes only the association between the driver and the qualification.
// TODO: Confirm with the lecturer whether existing trips restrict qualification removal.
    public static void removeQualificationFromDriver(long driverId, long qualificationId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Driver driver = session.find(Driver.class, driverId);

                if (driver == null) {
                    throw new IllegalArgumentException(
                            "Driver with id " + driverId + " does not exist!");
                }

                Qualification qualification =
                        session.find(Qualification.class, qualificationId);

                if (qualification == null) {
                    throw new IllegalArgumentException(
                            "Qualification with id " + qualificationId + " does not exist!");
                }

                if (!driver.getQualifications().contains(qualification)) {
                    throw new IllegalArgumentException(
                            "Driver with id " + driverId +
                                    " does not have qualification with id " +
                                    qualificationId + "!");
                }

                driver.removeQualification(qualification);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    // Physically deletes the driver and the links to their qualifications.
// TODO: Confirm with the lecturer how to handle drivers with existing trips.
    public static void deleteById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Driver driver = session.find(Driver.class, id);

                if (driver == null) {
                    throw new IllegalArgumentException(
                            "Driver with id " + id + " does not exist!");
                }

                session.remove(driver);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    private static Set<Qualification> findQualificationsByIds(
            Session session, Set<Long> qualificationIds) {

        if (qualificationIds == null || qualificationIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver must have at least one qualification!");
        }

        Set<Qualification> qualifications = new HashSet<>(
                session.createQuery(
                                "FROM Qualification q WHERE q.id IN (:ids)",
                                Qualification.class)
                        .setParameterList("ids", qualificationIds)
                        .getResultList()
        );

        Set<Long> missingIds = new HashSet<>(qualificationIds);

        for (Qualification qualification : qualifications) {
            missingIds.remove(qualification.getId());
        }

        if (!missingIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unknown qualification IDs: " + missingIds);
        }

        return qualifications;
    }
}