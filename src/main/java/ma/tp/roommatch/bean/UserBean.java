package ma.tp.roommatch.bean;

import jakarta.enterprise.context.RequestScoped;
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
    private User loggedUser; // 👈 utilisateur connecté
    private UserService userService = new UserService();

    private String email;
    private String password;

    // ================= GETTERS / SETTERS =================

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // ================= REGISTER =================

    public String save() {

        if (userService.emailExists(user.getEmail())) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Email déjà utilisé", null));
            return null;
        }

        user.setMotDePasse(hashPassword(user.getMotDePasse()));

        userService.create(user);

        loggedUser = user;   // 🔥 FIX
        user = new User();   // 🔥 FIX

        return "/views/dashboard.xhtml?faces-redirect=true";
    }

    // ================= LOGIN =================

    public String login() {

        if (email == null || password == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage("Champs obligatoires"));
            return null;
        }

        String hashedPassword = hashPassword(password);

        User u = userService.findByEmailAndPassword(email, hashedPassword);

        if (u != null) {


            loggedUser = u;

            return "/views/dashboard.xhtml?faces-redirect=true";
        }

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage("Email ou mot de passe incorrect"));

        return null;
    }

    // ================= HASH =================

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();

            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }

            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public User getLoggedUser() {
        return loggedUser;
    }

    public void setLoggedUser(User loggedUser) {
        this.loggedUser = loggedUser;
    }

    public String logout() {
        loggedUser = null;
        user = new User(); // reset formulaire
        email = null;
        password = null;
        return "/views/index.xhtml?faces-redirect=true";
    }

    private List<User> matches;

    public List<User> getMatches() {

        if (loggedUser == null) {
            return null;
        }

        List<User> allUsers = userService.findAllExcept(loggedUser);

        // TRI PAR SCORE (du meilleur au pire)
        allUsers.sort((u1, u2) ->
                userService.calculateScore(u2, loggedUser)
                        - userService.calculateScore(u1, loggedUser)
        );

        return allUsers;
    }

    public int getScore(User u) {
        return userService.calculateScore(loggedUser, u);
    }

    public String checkLogin() {
        if (loggedUser == null) {
            return "/views/login.xhtml?faces-redirect=true";
        }
        return null;
    }

    public int calculateScore(User u) {
        return userService.calculateScore(loggedUser, u);
    }

    private final RequestService requestService = new RequestService();

    public String sendRequest(User receiver) {

        requestService.sendRequest(loggedUser, receiver);

        System.out.println("Request sent to " + receiver.getNom());

        return null;
    }

    public List<Request> getReceivedRequests() {
        return requestService.getReceivedRequests(loggedUser);
    }


    public List<Request> getSentRequests() {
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

    private String requestView = "received"; // par défaut

    public String getRequestView() {
        return requestView;
    }

    public void showReceived() {
        requestView = "received";
    }

    public void showSent() {
        requestView = "sent";
    }

}