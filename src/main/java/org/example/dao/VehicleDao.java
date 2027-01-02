package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.dto.VehicleResponseDto;
import org.example.entity.TransportCompany;
import org.example.entity.Vehicle;
import org.example.entity.VehicleType;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class VehicleDao {

    private static final String VEHICLE_RESPONSE_QUERY =
            "SELECT new org.example.dto.VehicleResponseDto(" +
                    "v.id, v.vehicleNumber, vt.id, vt.name, " +
                    "tc.id, tc.name, q.id, q.name, " +
                    "v.loadCapacity, v.passengerCapacity) " +
                    "FROM Vehicle v " +
                    "JOIN v.vehicleType vt " +
                    "JOIN v.transportCompany tc " +
                    "JOIN vt.qualification q";

    public static void save(long transportCompanyId, long vehicleTypeId, Vehicle vehicle) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                VehicleType vehicleType = VehicleTypeDao.findById(session, vehicleTypeId);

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
    }

    public static Vehicle findById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT v FROM Vehicle v " +
                                    "JOIN FETCH v.transportCompany " +
                                    "JOIN FETCH v.vehicleType vt " +
                                    "JOIN FETCH vt.qualification " +
                                    "WHERE v.id = :id", Vehicle.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    public static List<VehicleResponseDto> findAll() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(VEHICLE_RESPONSE_QUERY, VehicleResponseDto.class)
                    .getResultList();
        }
    }

    public static List<VehicleResponseDto> findByTransportCompanyId(long transportCompanyId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            VEHICLE_RESPONSE_QUERY + " WHERE tc.id = :transportCompanyId",
                            VehicleResponseDto.class)
                    .setParameter("transportCompanyId", transportCompanyId)
                    .getResultList();
        }
    }

    // Updates vehicle details while preserving ownership and trip associations.
// TODO: Confirm with the lecturer whether vehicle type and capacity
// changes should be allowed for vehicles with existing trips.
    public static void update(long id, long vehicleTypeId, Vehicle vehicle) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Vehicle existingVehicle = session.find(Vehicle.class, id);

                if (existingVehicle == null) {
                    throw new IllegalArgumentException(
                            "Vehicle with id " + id + " does not exist!");
                }

                VehicleType vehicleType = VehicleTypeDao.findById(session, vehicleTypeId);

                if (vehicleType == null) {
                    throw new IllegalArgumentException(
                            "Vehicle type with id " + vehicleTypeId + " does not exist!");
                }

                existingVehicle.setVehicleNumber(vehicle.getVehicleNumber());
                existingVehicle.setVehicleType(vehicleType);
                existingVehicle.setLoadCapacity(vehicle.getLoadCapacity());
                existingVehicle.setPassengerCapacity(vehicle.getPassengerCapacity());

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    // Currently performs physical deletion of the vehicle.
// TODO: Confirm with the lecturer how to handle vehicles with existing trips.
    public static void deleteById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Vehicle existingVehicle = session.find(Vehicle.class, id);

                if (existingVehicle == null) {
                    throw new IllegalArgumentException(
                            "Vehicle with id " + id + " does not exist!");
                }

                session.remove(existingVehicle);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
}