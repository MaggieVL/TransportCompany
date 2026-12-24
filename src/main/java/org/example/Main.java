package org.example;

import org.example.configuration.SessionFactoryUtil;
import org.hibernate.Session;

public class Main {
    public static void main(String[] args) {

        try (Session session = SessionFactoryUtil
                .getSessionFactory().openSession()) {

            String database = session
                    .createNativeQuery("SELECT DATABASE()", String.class)
                    .getSingleResult();

            System.out.println("Connected to: " + database);
        }
    }
}