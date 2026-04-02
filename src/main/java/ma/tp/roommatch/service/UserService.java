package ma.tp.roommatch.service;

import ma.tp.roommatch.model.User;
import ma.tp.roommatch.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;
import java.lang.Math;

public class UserService {

    // ================= CREATE =================
    public void create(User user) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            if (session != null) session.close();
        }
    }

    // ================= UPDATE =================
    public void update(User user) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.merge(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            if (session != null) session.close();
        }
    }

    // ================= CHECK EMAIL =================
    public boolean emailExists(String email) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            String hql = "SELECT 1 FROM User WHERE email = :email";
            Query<Integer> query = session.createQuery(hql, Integer.class);
            query.setParameter("email", email);
            query.setMaxResults(1);
            return query.uniqueResult() != null;
        } finally {
            session.close();
        }
    }

    // ================= LOGIN QUERY =================
    public User findByEmailAndPassword(String email, String password) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            String hql = "FROM User WHERE email = :email AND motDePasse = :password";
            Query<User> query = session.createQuery(hql, User.class);
            query.setParameter("email", email);
            query.setParameter("password", password);
            return query.uniqueResult();
        } finally {
            session.close();
        }
    }

    // ================= FIND ALL EXCEPT =================
    public List<User> findAllExcept(User currentUser) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<User> query = session.createQuery(
                    "FROM User WHERE id != :id", User.class
            );
            query.setParameter("id", currentUser.getId());
            return query.list();
        } finally {
            session.close();
        }
    }

    // ================= CALCULATE SCORE =================
    public int calculateScore(User u1, User u2) {
        if (u1 == null || u2 == null) return 0;

        int score = 0;

        if (u1.getProprete() != null && u1.getProprete().equals(u2.getProprete()))
            score += 30;

        if (u1.getHabitudes() != null && u1.getHabitudes().equals(u2.getHabitudes()))
            score += 30;

        if (u1.getHoraires() != null && u1.getHoraires().equals(u2.getHoraires()))
            score += 30;

        if (Math.abs(u1.getBudget() - u2.getBudget()) < 500)
            score += 10;

        return score;
    }
}