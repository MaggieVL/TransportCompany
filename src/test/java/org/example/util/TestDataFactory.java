package org.example.util;

import lombok.RequiredArgsConstructor;
import org.example.entity.Client;
import org.example.entity.TransportCompany;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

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

            session.persist(company);
            transaction.commit();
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

            session.persist(client);
            transaction.commit();
        }

        return client;
    }

    public void linkClientToTransportCompany(long transportCompanyId, long clientId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            TransportCompany company =
                    session.find(TransportCompany.class, transportCompanyId);

            Client client = session.find(Client.class, clientId);

            company.addClient(client);

            transaction.commit();
        }
    }
}