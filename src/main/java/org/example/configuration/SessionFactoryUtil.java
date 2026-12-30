package org.example.configuration;

import org.example.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.service.ServiceRegistry;

public class SessionFactoryUtil {
    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            Configuration configuration = new Configuration();

            configuration.addAnnotatedClass(TransportCompany.class);
            configuration.addAnnotatedClass(Person.class);
            configuration.addAnnotatedClass(Driver.class);
            configuration.addAnnotatedClass(Client.class);
            configuration.addAnnotatedClass(Qualification.class);
            configuration.addAnnotatedClass(VehicleType.class);
            configuration.addAnnotatedClass(Vehicle.class);
            configuration.addAnnotatedClass(Trip.class);
            configuration.addAnnotatedClass(Cargo.class);
            configuration.addAnnotatedClass(TripClient.class);

            ServiceRegistry serviceRegistry
                    = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties()).build();

            sessionFactory = configuration.buildSessionFactory(serviceRegistry);
        }
        return sessionFactory;
    }
}
