package org.example.util;

import lombok.RequiredArgsConstructor;
import org.example.constants.QualificationConstants;
import org.example.entity.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@RequiredArgsConstructor
public class TestDataFactory {

    private final SessionFactory sessionFactory;

    public TransportCompany persistTransportCompany(
            String name, String phoneNumber, String email) {

        TransportCompany company = TransportCompany.builder()
                .name(name)
                .address("Sofia, Bulgaria")
                .phoneNumber(phoneNumber)
                .email(email)
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.persist(company);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }

        return company;
    }

    public Client persistClient(String firstName, String lastName,
                                String phoneNumber, String email) {
        Client client = new Client();

        client.setFirstName(firstName);
        client.setLastName(lastName);
        client.setPhoneNumber(phoneNumber);
        client.setEmail(email);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.persist(client);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }

        return client;
    }

    public void linkClientToTransportCompany(long transportCompanyId, long clientId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany company =
                        session.find(TransportCompany.class, transportCompanyId);

                if (company == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                Client client = session.find(Client.class, clientId);

                if (client == null) {
                    throw new IllegalArgumentException(
                            "Client with id " + clientId + " does not exist!");
                }

                company.addClient(client);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public Qualification persistQualification(String name) {
        Qualification qualification = new Qualification();
        qualification.setName(name);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.persist(qualification);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }

        return qualification;
    }

    public VehicleType persistVehicleType(String name, long qualificationId) {
        return persistVehicleType(
                name, qualificationId, new BigDecimal("500.00"), 2);
    }

    public VehicleType persistVehicleType(String name,
                                          long qualificationId,
                                          BigDecimal maxLoadCapacity,
                                          Integer maxPassengerCapacity) {
        VehicleType vehicleType = new VehicleType();

        vehicleType.setName(name);
        vehicleType.setMaxLoadCapacity(maxLoadCapacity);
        vehicleType.setMaxPassengerCapacity(maxPassengerCapacity);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Qualification qualification =
                        session.find(Qualification.class, qualificationId);

                if (qualification == null) {
                    throw new IllegalArgumentException(
                            "Qualification with id " + qualificationId + " does not exist!");
                }

                vehicleType.setQualification(qualification);

                session.persist(vehicleType);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }

        return vehicleType;
    }

    public Vehicle persistVehicle(String vehicleNumber,
                                  long transportCompanyId,
                                  long vehicleTypeId) {
        return persistVehicle(
                vehicleNumber, transportCompanyId, vehicleTypeId,
                new BigDecimal("400.00"), 1);
    }

    public Vehicle persistVehicle(String vehicleNumber,
                                  long transportCompanyId,
                                  long vehicleTypeId,
                                  BigDecimal loadCapacity,
                                  Integer passengerCapacity) {
        Vehicle vehicle = new Vehicle();

        vehicle.setVehicleNumber(vehicleNumber);
        vehicle.setLoadCapacity(loadCapacity);
        vehicle.setPassengerCapacity(passengerCapacity);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                VehicleType vehicleType =
                        session.find(VehicleType.class, vehicleTypeId);

                if (vehicleType == null) {
                    throw new IllegalArgumentException(
                            "Vehicle type with id " + vehicleTypeId + " does not exist!");
                }

                vehicle.setTransportCompany(transportCompany);
                vehicle.setVehicleType(vehicleType);

                session.persist(vehicle);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }

        return vehicle;
    }

    public Driver persistDriver(String firstName,
                                String lastName,
                                String phoneNumber,
                                BigDecimal salary,
                                long transportCompanyId,
                                Set<Long> qualificationIds) {

        Driver driver = new Driver();
        driver.setFirstName(firstName);
        driver.setLastName(lastName);
        driver.setPhoneNumber(phoneNumber);
        driver.setSalary(salary);

        if (qualificationIds == null || qualificationIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver must have at least one qualification!");
        }

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                driver.setTransportCompany(transportCompany);

                Set<Qualification> qualifications = new HashSet<>();
                boolean hasDrivingCategory = false;

                for (Long qualificationId : qualificationIds) {
                    Qualification qualification =
                            session.find(Qualification.class, qualificationId);

                    if (qualification == null) {
                        throw new IllegalArgumentException(
                                "Qualification with id " + qualificationId + " does not exist!");
                    }

                    qualifications.add(qualification);

                    if (QualificationConstants.DRIVING_CATEGORIES
                            .contains(qualification.getName())) {
                        hasDrivingCategory = true;
                    }
                }

                if (!hasDrivingCategory) {
                    throw new IllegalArgumentException(
                            "Driver must have at least one driving category!");
                }

                driver.setQualifications(qualifications);

                session.persist(driver);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }

        return driver;
    }

    public Trip persistTrip(long transportCompanyId,
                            long driverId,
                            long vehicleId) {

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                Driver driver = session.find(Driver.class, driverId);

                if (driver == null) {
                    throw new IllegalArgumentException(
                            "Driver with id " + driverId + " does not exist!");
                }

                Vehicle vehicle = session.find(Vehicle.class, vehicleId);

                if (vehicle == null) {
                    throw new IllegalArgumentException(
                            "Vehicle with id " + vehicleId + " does not exist!");
                }

                LocalDateTime startDate = LocalDateTime.now().minusDays(2);

                Trip trip = Trip.builder()
                        .origin("Sofia")
                        .destination("Plovdiv")
                        .startDate(startDate)
                        .endDate(startDate.plusHours(3))
                        .transportCompany(transportCompany)
                        .driver(driver)
                        .vehicle(vehicle)
                        .build();

                session.persist(trip);
                transaction.commit();

                return trip;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
}