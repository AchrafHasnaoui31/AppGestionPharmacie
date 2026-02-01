package Pharmacie.model;

import java.time.LocalDate;

/**
 * Medical device implementation
 */
public class AppareilMedical implements Vendable {
    private long id;
    private long numserie;
    private String nom;
    private String marque;
    private double prix;
    private LocalDate dateExpiration;
    private int quantiteStock;
    private String description;
    
    public AppareilMedical() {}
    
    public AppareilMedical(long numserie, String nom, String marque, double prix,
                           LocalDate dateExpiration) {
        this.numserie = numserie;
        this.nom = nom;
        this.marque = marque;
        this.prix = prix;
        this.dateExpiration = dateExpiration;
        this.quantiteStock = 1;
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public long getNumserie() { return numserie; }
    public void setNumserie(long numserie) { this.numserie = numserie; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    
    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { 
        this.dateExpiration = dateExpiration; 
    }
    
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { 
        this.quantiteStock = quantiteStock; 
    }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { 
        this.description = description; 
    }
    
    @Override
    public double getTranche() {
        return prix / 3; // Divided into 3 payment tranches
    }
    
    @Override
    public String toString() {
        return String.format("Appareil Medical [serie=%d, nom=%s, marque=%s, prix=%.2f, expiration=%s]",
                numserie, nom, marque, prix, dateExpiration);
    }
}

