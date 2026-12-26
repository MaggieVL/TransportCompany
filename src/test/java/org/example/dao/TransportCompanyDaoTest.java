package org.example.dao;

import org.example.dto.TransportCompanyResponseDto;
import org.example.entity.TransportCompany;
import org.h2.tools.Server;
import org.example.configuration.SessionFactoryUtil;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.Session;
import org.hibernate.jdbc.ReturningWork;
import org.junit.jupiter.api.function.Executable;

import jakarta.persistence.PersistenceException;

class TransportCompanyDaoTest {

    private static SessionFactory sessionFactory;
    private static Server webServer;

    @BeforeAll
    static void setup() throws SQLException {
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

        webServer = Server.createWebServer("-web", "-webPort", "8082")
                .start();

        System.out.println("H2 console: " + webServer.getURL());
    }

    @BeforeEach
    void initTests() {
        sessionFactory.getSchemaManager().truncateMappedObjects();
    }

    @AfterAll
    static void close() {
        if (webServer != null) {
            webServer.stop();
        }

        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }

    @Test
    public void givenH2Database_whenOpenSession_thenSessionIsOpen() {
        try (Session session = sessionFactory.openSession()) {
            assertTrue(session.isOpen());
        }
    }

    @Test
    public void givenTransportCompany_whenSave_thenGetOk() {
        TransportCompany transportCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("Sofia, Bulgaria")
                .phoneNumber("+359888123456")
                .email("office@speedtransport.com")
                .build();

        TransportCompanyDao.save(transportCompany);

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, transportCompany.getId());

            assertNotNull(companyFound);
            assertEquals("Speed Transport", companyFound.getName());
            assertEquals("Sofia, Bulgaria", companyFound.getAddress());
            assertEquals("+359888123456", companyFound.getPhoneNumber());
            assertEquals("office@speedtransport.com", companyFound.getEmail());
        }
    }

    @Test
    public void givenExistingCompanyId_whenFindById_thenReturnCompany() {
        TransportCompany transportCompany = TransportCompany.builder()
                .name("Global Logistics")
                .address("Plovdiv, Bulgaria")
                .phoneNumber("+359887654321")
                .email("office@globallogistics.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(transportCompany);
            transaction.commit();
        }

        TransportCompany companyFound = TransportCompanyDao.findById(
                transportCompany.getId());

        assertNotNull(companyFound);
        assertEquals(transportCompany.getId(), companyFound.getId());
        assertEquals("Global Logistics", companyFound.getName());
        assertEquals("Plovdiv, Bulgaria", companyFound.getAddress());
        assertEquals("+359887654321", companyFound.getPhoneNumber());
        assertEquals("office@globallogistics.com", companyFound.getEmail());
    }

    @Test
    public void givenNonExistingCompanyId_whenFindById_thenReturnNull() {
        long nonExistingId = 999L;

        TransportCompany companyFound = TransportCompanyDao.findById(nonExistingId);
        assertNull(companyFound);
    }

    @Test
    public void givenTransportCompanies_whenFindAll_thenReturnAllCompanyDtos() {
        TransportCompany firstCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("Sofia, Bulgaria")
                .phoneNumber("+359888123456")
                .email("office@speedtransport.com")
                .build();

        TransportCompany secondCompany = TransportCompany.builder()
                .name("Global Logistics")
                .address("Plovdiv, Bulgaria")
                .phoneNumber("+359887654321")
                .email("office@globallogistics.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(firstCompany);
            session.persist(secondCompany);

            transaction.commit();
        }

        List<TransportCompanyResponseDto> companiesFound = TransportCompanyDao.findAll();
        assertEquals(2, companiesFound.size());
        companiesFound.sort(
                Comparator.comparing(TransportCompanyResponseDto::getName)
        );

        TransportCompanyResponseDto firstCompanyFound = companiesFound.get(0);

        assertNotNull(firstCompanyFound);
        assertEquals(secondCompany.getId(), firstCompanyFound.getId());
        assertEquals("Global Logistics", firstCompanyFound.getName());
        assertEquals("Plovdiv, Bulgaria", firstCompanyFound.getAddress());
        assertEquals("+359887654321", firstCompanyFound.getPhoneNumber());
        assertEquals("office@globallogistics.com", firstCompanyFound.getEmail());

        TransportCompanyResponseDto secondCompanyFound = companiesFound.get(1);

        assertNotNull(secondCompanyFound);
        assertEquals(firstCompany.getId(), secondCompanyFound.getId());
        assertEquals("Speed Transport", secondCompanyFound.getName());
        assertEquals("Sofia, Bulgaria", secondCompanyFound.getAddress());
        assertEquals("+359888123456", secondCompanyFound.getPhoneNumber());
        assertEquals("office@speedtransport.com", secondCompanyFound.getEmail());
    }

    @Test
    public void givenNoTransportCompanies_whenFindAll_thenReturnEmptyList() {
        List<TransportCompanyResponseDto> companiesFound = TransportCompanyDao.findAll();

        assertNotNull(companiesFound);
        assertTrue(companiesFound.isEmpty());
    }

    @Test
    public void givenExistingCompany_whenUpdate_thenCompanyIsUpdated() {
        TransportCompany originalCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("Sofia, Bulgaria")
                .phoneNumber("+359888123456")
                .email("office@speedtransport.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(originalCompany);
            transaction.commit();
        }

        TransportCompany updatedCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("Varna, Bulgaria")
                .phoneNumber("+359889654321")
                .email("office@expresstransport.com")
                .build();

        TransportCompanyDao.update(originalCompany.getId(), updatedCompany);

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, originalCompany.getId());

            assertNotNull(companyFound);
            assertEquals(originalCompany.getId(), companyFound.getId());
            assertEquals("Express Transport", companyFound.getName());
            assertEquals("Varna, Bulgaria", companyFound.getAddress());
            assertEquals("+359889654321", companyFound.getPhoneNumber());
            assertEquals("office@expresstransport.com", companyFound.getEmail());
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenUpdate_thenThrowIllegalArgumentException() {
        long nonExistingId = 999L;

        TransportCompany updatedCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("Varna, Bulgaria")
                .phoneNumber("+359889654321")
                .email("office@expresstransport.com")
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        TransportCompanyDao.update(nonExistingId, updatedCompany);
                    }
                }
        );

        assertEquals(
                "Transport company with id " + nonExistingId + " does not exist!",
                exception.getMessage()
        );
    }

    @Test
    public void givenExistingEmail_whenUpdate_thenRollbackTransaction() {
        TransportCompany firstCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("Sofia, Bulgaria")
                .phoneNumber("+359888123456")
                .email("office@speedtransport.com")
                .build();

        TransportCompany secondCompany = TransportCompany.builder()
                .name("Global Logistics")
                .address("Plovdiv, Bulgaria")
                .phoneNumber("+359887654321")
                .email("office@globallogistics.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(firstCompany);
            session.persist(secondCompany);

            transaction.commit();
        }

        TransportCompany updatedCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("Varna, Bulgaria")
                .phoneNumber("+359889654321")
                .email("office@globallogistics.com")
                .build();

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        TransportCompanyDao.update(firstCompany.getId(), updatedCompany);
                    }
                }
        );

        Throwable cause = exception;

        while (cause.getCause() != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23505", ((SQLException) cause).getSQLState());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, firstCompany.getId());

            assertNotNull(companyFound);
            assertEquals(firstCompany.getId(), companyFound.getId());
            assertEquals("Speed Transport", companyFound.getName());
            assertEquals("Sofia, Bulgaria", companyFound.getAddress());
            assertEquals("+359888123456", companyFound.getPhoneNumber());
            assertEquals("office@speedtransport.com", companyFound.getEmail());
        }
    }

    @Test
    public void givenExistingCompanyId_whenDeleteById_thenCompanyIsDeleted() {
        TransportCompany transportCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("Sofia, Bulgaria")
                .phoneNumber("+359888123456")
                .email("office@speedtransport.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(transportCompany);

            transaction.commit();
        }

        TransportCompanyDao.deleteById(transportCompany.getId());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, transportCompany.getId());

            assertNull(companyFound);
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenDeleteById_thenThrowIllegalArgumentException() {
        long nonExistingId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        TransportCompanyDao.deleteById(nonExistingId);
                    }
                }
        );

        assertEquals(
                "Transport company with id " + nonExistingId + " does not exist!",
                exception.getMessage()
        );
    }
}