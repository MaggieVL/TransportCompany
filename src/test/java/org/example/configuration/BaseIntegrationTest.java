package org.example.configuration;

import org.h2.tools.Server;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.jdbc.ReturningWork;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.example.util.TestDataFactory;

public abstract class BaseIntegrationTest {
    protected static SessionFactory sessionFactory;
    protected static TestDataFactory testDataFactory;
    private static Server webServer;

    @BeforeAll
    protected static void setup() throws SQLException {
        String databaseUrl = new Configuration()
                .getProperties()
                .getProperty("hibernate.connection.url");

        assertEquals(
                "jdbc:h2:mem:transport_company_test;DB_CLOSE_DELAY=-1",
                databaseUrl,
                "Tests must use the H2 test database!"
        );

        sessionFactory = SessionFactoryUtil.getSessionFactory();

        try (Session session = sessionFactory.openSession()) {
            String databaseName = session.doReturningWork(
                    new ReturningWork<String>() {
                        @Override
                        public String execute(Connection connection) throws SQLException {
                            return connection.getMetaData().getDatabaseProductName();
                        }
                    }
            );

            assertEquals("H2", databaseName,
                    "Tests must use the H2 database!");
        }

        testDataFactory = new TestDataFactory(sessionFactory);

        webServer = Server.createWebServer("-web", "-webPort", "8082")
                .start();

        System.out.println("H2 console: " + webServer.getURL());
    }

    @BeforeEach
    protected void initTests() {
        sessionFactory.getSchemaManager().truncateMappedObjects();
    }

    @AfterAll
    protected static void close() {
        if (webServer != null) {
            webServer.stop();
        }

        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
