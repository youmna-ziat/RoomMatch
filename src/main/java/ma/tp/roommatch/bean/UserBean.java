package ma.tp.roommatch.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import ma.tp.roommatch.model.User;
import ma.tp.roommatch.service.UserService;

@Named("userBean") // nom utilisé dans la page JSF
@RequestScoped // durée de vie = une requête
public class UserBean {

    private User user = new User();

    private UserService userService = new UserService();

    // getters & setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // méthode appelée par le bouton JSF
    public String save() {
        userService.create(user);
        System.out.println("Utilisateur enregistré via JSF !");
        return "/views/success.xhtml?faces-redirect=true"; // navigation
    }
}