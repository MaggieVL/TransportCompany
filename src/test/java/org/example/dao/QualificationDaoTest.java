package org.example.dao;

import org.example.configuration.BaseIntegrationTest;
import org.example.entity.Qualification;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.hibernate.Session;

class QualificationDaoTest extends BaseIntegrationTest {

    @Test
    public void givenMultipleQualifications_whenFindAll_thenReturnAllQualifications() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        List<Qualification> qualifications = QualificationDao.findAll();

        assertEquals(3, qualifications.size());

        Map<Long, String> expected = Map.of(
                categoryB.getId(), "CATEGORY_B",
                categoryC.getId(), "CATEGORY_C",
                hazmat.getId(), "HAZMAT"
        );

        Map<Long, String> actual = new HashMap<>();

        for (Qualification qualification : qualifications) {
            actual.put(qualification.getId(), qualification.getName());
        }

        assertEquals(expected, actual);
    }

    @Test
    public void givenNoQualifications_whenFindAll_thenReturnEmptyList() {
        List<Qualification> qualifications = QualificationDao.findAll();

        assertTrue(qualifications.isEmpty());
    }

    @Test
    public void givenUnsortedQualifications_whenFindAll_thenReturnQualificationsOrderedByName() {
        testDataFactory.persistQualification("HAZMAT");
        testDataFactory.persistQualification("CATEGORY_C");
        testDataFactory.persistQualification("FLAMMABLE");
        testDataFactory.persistQualification("CATEGORY_B");

        List<Qualification> qualifications = QualificationDao.findAll();

        assertEquals(4, qualifications.size());
        assertEquals("CATEGORY_B", qualifications.get(0).getName());
        assertEquals("CATEGORY_C", qualifications.get(1).getName());
        assertEquals("FLAMMABLE", qualifications.get(2).getName());
        assertEquals("HAZMAT", qualifications.get(3).getName());
    }

    @Test
    public void givenOneExistingId_whenFindByIds_thenReturnMatchingQualification() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Set<Qualification> qualifications =
                QualificationDao.findByIds(Set.of(categoryB.getId()));

        assertEquals(1, qualifications.size());

        Qualification foundQualification = qualifications.iterator().next();

        assertEquals(categoryB.getId(), foundQualification.getId());
        assertEquals(categoryB.getName(), foundQualification.getName());
    }

    @Test
    public void givenMultipleExistingIds_whenFindByIds_thenReturnOnlyRequestedQualifications() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        testDataFactory.persistQualification("HAZMAT");

        Set<Qualification> qualifications = QualificationDao.findByIds(
                Set.of(categoryB.getId(), categoryC.getId()));

        assertEquals(2, qualifications.size());

        Map<Long, String> expected = Map.of(
                categoryB.getId(), "CATEGORY_B",
                categoryC.getId(), "CATEGORY_C"
        );

        Map<Long, String> actual = new HashMap<>();

        for (Qualification qualification : qualifications) {
            actual.put(qualification.getId(), qualification.getName());
        }

        assertEquals(expected, actual);
    }

    @Test
    public void givenNullIds_whenFindByIds_thenIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QualificationDao.findByIds(null)
        );

        assertEquals("Qualification IDs cannot be null!", exception.getMessage());
    }

    @Test
    public void givenEmptyIds_whenFindByIds_thenReturnEmptySet() {
        Set<Qualification> qualifications = QualificationDao.findByIds(Set.of());

        assertTrue(qualifications.isEmpty());
    }

    @Test
    public void givenNonExistingIds_whenFindByIds_thenIllegalArgumentException() {
        Set<Long> nonExistingIds = Set.of(998L, 999L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QualificationDao.findByIds(nonExistingIds)
        );

        assertTrue(exception.getMessage().startsWith("Unknown qualification IDs:"));
        assertTrue(exception.getMessage().contains("998"));
        assertTrue(exception.getMessage().contains("999"));
    }

    @Test
    public void givenExistingAndNonExistingIds_whenFindByIds_thenReportOnlyMissingIds() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> ids = Set.of(categoryB.getId(), categoryC.getId(), 999L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QualificationDao.findByIds(ids)
        );

        assertEquals("Unknown qualification IDs: [999]", exception.getMessage());
    }

    @Test
    public void givenOpenSession_whenFindByIds_thenSessionRemainsOpenAndQualificationsAreManaged() {
        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        Set<Long> ids = Set.of(categoryB.getId(), categoryC.getId());

        try (Session session = sessionFactory.openSession()) {
            Set<Qualification> qualifications =
                    QualificationDao.findByIds(session, ids);

            assertTrue(session.isOpen());
            assertEquals(2, qualifications.size());

            for (Qualification qualification : qualifications) {
                assertTrue(session.contains(qualification));
                assertTrue(ids.contains(qualification.getId()));
            }
        }
    }


}