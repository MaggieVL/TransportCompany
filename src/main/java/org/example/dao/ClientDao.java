package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Client;
import org.example.entity.TransportCompany;
import org.hibernate.Session;
import org.hibernate.Transaction;

import org.example.dto.ClientResponseDto;

import java.util.List;

public class ClientDao {

    public static void save(long transportCompanyId, Client client) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                session.persist(client);
                transportCompany.addClient(client);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public static Client findById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Client.class, id);
        }
    }

    public static List<ClientResponseDto> findAll() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT new org.example.dto.ClientResponseDto(" +
                                    "c.id, c.firstName, c.lastName, c.phoneNumber, c.email) " +
                                    "FROM Client c", ClientResponseDto.class)
                    .getResultList();
        }
    }

    public static List<ClientResponseDto> findByTransportCompanyId(long transportCompanyId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT new org.example.dto.ClientResponseDto(" +
                                    "c.id, c.firstName, c.lastName, c.phoneNumber, c.email) " +
                                    "FROM Client c " +
                                    "JOIN c.transportCompanies tc " +
                                    "WHERE tc.id = :transportCompanyId",
                            ClientResponseDto.class)
                    .setParameter("transportCompanyId", transportCompanyId)
                    .getResultList();
        }
    }

    public static void update(long id, Client client) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Client existingClient = session.find(Client.class, id);

                if (existingClient == null) {
                    throw new IllegalArgumentException(
                            "Client with id " + id + " does not exist!");
                }

                existingClient.setFirstName(client.getFirstName());
                existingClient.setLastName(client.getLastName());
                existingClient.setPhoneNumber(client.getPhoneNumber());
                existingClient.setEmail(client.getEmail());

                session.persist(existingClient);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public static void addToTransportCompany(long transportCompanyId, long clientId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                Client client = session.find(Client.class, clientId);

                if (client == null) {
                    throw new IllegalArgumentException(
                            "Client with id " + clientId + " does not exist!");
                }

                if (transportCompany.getClients().contains(client)) {
                    throw new IllegalArgumentException(
                            "Client with id " + clientId +
                                    " already belongs to transport company with id " +
                                    transportCompanyId + "!");
                }

                transportCompany.addClient(client);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    // Removes the association between a client and a transport company
// without deleting the client.
// TODO: Clarify whether a client can exist without any associated
// transport companies after consulting the lecturer.
    public static void removeFromTransportCompany(long transportCompanyId, long clientId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                TransportCompany transportCompany =
                        session.find(TransportCompany.class, transportCompanyId);

                if (transportCompany == null) {
                    throw new IllegalArgumentException(
                            "Transport company with id " + transportCompanyId + " does not exist!");
                }

                Client client = session.find(Client.class, clientId);

                if (client == null) {
                    throw new IllegalArgumentException(
                            "Client with id " + clientId + " does not exist!");
                }

                if (!transportCompany.getClients().contains(client)) {
                    throw new IllegalArgumentException(
                            "Client with id " + clientId +
                                    " does not belong to transport company with id " +
                                    transportCompanyId + "!");
                }

                transportCompany.removeClient(client);

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    // Currently performs physical deletion of the client.
// TODO: Clarify the deletion strategy after consulting the lecturer.
    public static void deleteById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                Client existingClient = session.find(Client.class, id);

                if (existingClient == null) {
                    throw new IllegalArgumentException(
                            "Client with id " + id + " does not exist!");
                }

                session.remove(existingClient);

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
