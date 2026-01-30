package Pharmacie;

import java.time.LocalDate;

public class AppareilMedical implements Vendable {
    private String nom;
    private double prix;
    private LocalDate dateExpiration;

    public AppareilMedical(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
        this.dateExpiration = LocalDate.now();
    }

    @Override
    public double getTranche() {
        return prix / 3; // Divided into 3 tranches
    }

    @Override
    public String toString() {
        return String.format("Appareil Medical - nom: %s prix: %.2f expiration: %s\n", nom, prix, dateExpiration);
    }

    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    // Getters and setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }
}
