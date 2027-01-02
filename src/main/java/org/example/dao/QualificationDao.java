package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Qualification;
import org.hibernate.Session;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

public class QualificationDao {

    public static List<Qualification> findAll() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Qualification q ORDER BY q.name", Qualification.class)
                    .getResultList();
        }
    }

    public static Set<Qualification> findByIds(Set<Long> ids) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return findByIds(session, ids);
        }
    }

    static Set<Qualification> findByIds(Session session, Set<Long> ids) {
        if (ids == null) {
            throw new IllegalArgumentException(
                    "Qualification IDs cannot be null!");
        }

        if (ids.isEmpty()) {
            return new HashSet<>();
        }

        Set<Qualification> qualifications = new HashSet<>(
                session.createQuery(
                                "FROM Qualification q WHERE q.id IN (:ids)",
                                Qualification.class)
                        .setParameterList("ids", ids)
                        .getResultList()
        );

        Set<Long> missingIds = new HashSet<>(ids);

        for (Qualification qualification : qualifications) {
            missingIds.remove(qualification.getId());
        }

        if (!missingIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unknown qualification IDs: " + missingIds);
        }

        return qualifications;
    }
}