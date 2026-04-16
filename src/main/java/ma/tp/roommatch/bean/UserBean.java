package ma.tp.roommatch.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import ma.tp.roommatch.model.Request;
import ma.tp.roommatch.model.User;
import ma.tp.roommatch.service.UserService;
import ma.tp.roommatch.service.RequestService;

import java.security.MessageDigest;
import java.io.Serializable;
import java.util.List;

@Named("userBean")
@SessionScoped
public class UserBean implements Serializable {

    private User user = new User();
    private User loggedUser;
    private UserService userService = new UserService();

    private String email;
    private String password;

    // ✅ FIX: cache pour ne pas requêter la BDD à chaque render JSF
    private List<User> matches;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public User getLoggedUser() { return loggedUser; }
    public void setLoggedUser(User loggedUser) { this.loggedUser = loggedUser; }

    // ================= REGISTER =================

    public String save() {
        if (userService.emailExists(user.getEmail())) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email déjà utilisé", null));
            return null;
        }
        user.setMotDePasse(hashPassword(user.getMotDePasse()));
        userService.create(user);
        loggedUser = user;
        user = new User();
        matches = null;
        return "/views/dashboard.xhtml?faces-redirect=true";
    }

    // ================= LOGIN =================

    public String login() {
        if (email == null || password == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Champs obligatoires"));
            return null;
        }
        String hashedPassword = hashPassword(password);
        User u = userService.findByEmailAndPassword(email, hashedPassword);
        if (u != null) {
            loggedUser = u;
            matches = null; // reset cache à chaque login
            return "/views/dashboard.xhtml?faces-redirect=true";
        }
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email ou mot de passe incorrect", null));
        return null;
    }

    // ================= LOGOUT =================

    public String logout() {
        loggedUser = null;
        user = new User();
        email = null;
        password = null;
        matches = null;
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/index.xhtml?faces-redirect=true";
    }

    // ================= UPDATE PROFILE =================

    public String updateProfile() {
        if (loggedUser == null) return "/views/login.xhtml?faces-redirect=true";
        userService.update(loggedUser);
        matches = null; // reset cache après modification du profil
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Profil mis à jour avec succès !", null));
        return null;
    }

    // ================= HASH =================

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ================= GUARDS =================

    public String checkIndex() {
        if (loggedUser != null) return "/views/dashboard.xhtml?faces-redirect=true";
        return null;
    }

    public String checkLogin() {
        if (loggedUser == null) return "/views/login.xhtml?faces-redirect=true";
        return null;
    }

    // ================= MATCHES =================

    public List<User> getMatches() {
        if (loggedUser == null) return null;
        // ✅ FIX: mise en cache — évite une requête BDD à chaque appel JSF
        if (matches == null) {
            matches = userService.findAllExcept(loggedUser);
            matches.sort((u1, u2) ->
                    userService.calculateScore(u2, loggedUser) - userService.calculateScore(u1, loggedUser));
        }
        return matches;
    }

    public int getScore(User u) {
        if (loggedUser == null || u == null) return 0;
        return userService.calculateScore(loggedUser, u);
    }

    public int calculateScore(User u) { return getScore(u); }

    // ================= REQUESTS =================

    private final RequestService requestService = new RequestService();

    public String sendRequest(User receiver) {
        if (loggedUser == null || receiver == null) return null;
        requestService.sendRequest(loggedUser, receiver);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Demande envoyée à " + receiver.getNom() + " !", null));
        return null;
    }

    public List<Request> getReceivedRequests() {
        if (loggedUser == null) return null;
        return requestService.getReceivedRequests(loggedUser);
    }

    public List<Request> getSentRequests() {
        if (loggedUser == null) return null;
        return requestService.getSentRequests(loggedUser);
    }

    public String acceptRequest(Request r) {
        requestService.updateStatus(r.getId(), "ACCEPTED");
        return null;
    }

    public String declineRequest(Request r) {
        requestService.updateStatus(r.getId(), "REJECTED");
        return null;
    }

    private String requestView = "received";
    public String getRequestView() { return requestView; }
    public void setRequestView(String requestView) { this.requestView = requestView; }
    public void showReceived() { requestView = "received"; }
    public void showSent()     { requestView = "sent"; }
}
