package ma.tp.roommatch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nom;
    private String email;
    private String motDePasse;

    private double budget;
    private String proprete;
    private String habitudes;
    private String horaires;

    @Column(length = 500)
    private String description;

    // ✅ Photo stockée en base (base64). Hibernate crée la colonne automatiquement.
    @Column(columnDefinition = "MEDIUMTEXT")
    private String photoUrl;

    public User() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public String getProprete() { return proprete; }
    public void setProprete(String proprete) { this.proprete = proprete; }

    public String getHabitudes() { return habitudes; }
    public void setHabitudes(String habitudes) { this.habitudes = habitudes; }

    public String getHoraires() { return horaires; }
    public void setHoraires(String horaires) { this.horaires = horaires; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
