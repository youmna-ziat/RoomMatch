import ma.tp.roommatch.util.HibernateUtil;
import ma.tp.roommatch.model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class TestHibernate {

    public static void main(String[] args) {

        Session session = null;
        Transaction tx = null;

        try {
            // Ouvrir session
            session = HibernateUtil.getSessionFactory().openSession();

            // Commencer transaction
            tx = session.beginTransaction();

            // Créer user
            User user = new User();
            user.setNom("Youmna");
            user.setEmail("youmna@test.com");
            user.setMotDePasse("1234");
            user.setBudget(2000);
            user.setProprete("élevé");
            user.setHabitudes("non-fumeur");
            user.setHoraires("matinal");
            user.setDescription("Test utilisateur");

            // Sauvegarder
            session.persist(user);

            // Valider
            tx.commit();

            System.out.println("✅ Utilisateur enregistré !");
        }

        catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }

        finally {
            if (session != null) session.close();
        }
    }
}