package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.VehicleType;
import org.hibernate.Session;
import java.util.List;

public class VehicleTypeDao {

    public static VehicleType findById(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return findById(session, id);
        }
    }

    static VehicleType findById(Session session, long id) {
        return session.createQuery(
                        "SELECT vt FROM VehicleType vt " +
                                "JOIN FETCH vt.qualification " +
                                "WHERE vt.id = :id",
                        VehicleType.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    public static List<VehicleType> findAll() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT vt FROM VehicleType vt " +
                                    "JOIN FETCH vt.qualification " +
                                    "ORDER BY vt.name",
                            VehicleType.class)
                    .getResultList();
        }
    }

}