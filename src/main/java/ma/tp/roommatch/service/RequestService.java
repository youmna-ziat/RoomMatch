package ma.tp.roommatch.service;

import ma.tp.roommatch.model.Request;
import ma.tp.roommatch.model.User;
import ma.tp.roommatch.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class RequestService {

    public void sendRequest(User sender, User receiver) {

        // ❌ éviter envoyer à soi-même
        if (sender.getId() == receiver.getId()) {
            return;
        }

        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            Request request = new Request();
            request.setSender(sender);
            request.setReceiver(receiver);
            request.setStatus("PENDING");

            session.persist(request);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            if (session != null) session.close();
        }
    }

    public void updateStatus(int requestId, String status) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Request r = session.get(Request.class, requestId);
        r.setStatus(status);

        tx.commit();
        session.close();
    }

    public List<Request> getReceivedRequests(User user) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            return session.createQuery(
                            "FROM Request WHERE receiver = :user", Request.class)
                    .setParameter("user", user)
                    .list();
        } finally {
            session.close();
        }
    }

    public List<Request> getSentRequests(User user) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            return session.createQuery(
                            "FROM Request WHERE sender = :user", Request.class)
                    .setParameter("user", user)
                    .list();
        } finally {
            session.close();
        }
    }
}