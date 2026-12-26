package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.dto.TransportCompanyResponseDto;
import org.example.entity.TransportCompany;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class TransportCompanyDao {

    public static void save(TransportCompany transportCompany) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.persist(transportCompany);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public static TransportCompany findById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(TransportCompany.class, id);
        }
    }

    public static List<TransportCompanyResponseDto> findAll() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT new org.example.dto.TransportCompanyResponseDto(" +
                                    "tc.id, tc.name, tc.address, tc.phoneNumber, tc.email) " +
                                    "FROM TransportCompany tc", TransportCompanyResponseDto.class)
                    .getResultList();
        }
    }

    public static void update(long id, TransportCompany transportCompany) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany existingCompany = session.find(TransportCompany.class, id);

                if (existingCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + id + " does not exist!");
                }

                existingCompany.setName(transportCompany.getName());
                existingCompany.setAddress(transportCompany.getAddress());
                existingCompany.setPhoneNumber(transportCompany.getPhoneNumber());
                existingCompany.setEmail(transportCompany.getEmail());

                session.persist(existingCompany);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public static void deleteById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany existingCompany = session.find(TransportCompany.class, id);

                if (existingCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + id + " does not exist!");
                }

                session.remove(existingCompany);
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