package org.example;

import org.example.configuration.DataInitializer;
import org.example.configuration.SessionFactoryUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class Main {
    public static void main(String[] args) {

        try (SessionFactory sessionFactory = SessionFactoryUtil.getSessionFactory()) {

            try (Session session = sessionFactory.openSession()) {
                String database = session
                        .createNativeQuery("SELECT DATABASE()", String.class)
                        .getSingleResult();

                System.out.println("Connected to: " + database);
            }

            DataInitializer dataInitializer = new DataInitializer(sessionFactory);
            dataInitializer.initialize();

            System.out.println("Reference data initialized successfully!");
        }
    }
}