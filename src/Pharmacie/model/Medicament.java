package Pharmacie.model;

import java.time.LocalDate;

/**
 * Abstract base class for all medications
 */
public abstract class Medicament implements Vendable {
    protected long id;
    protected static int c = 1;
    protected long numserie;
    protected long code;
    protected String nom;
    protected String type;
    protected double prix;
    protected LocalDate dateExpiration;
    protected String categorie;
    protected int quantiteStock;
    
    public Medicament() {
        this.code = c++;
    }
    
    public Medicament(long numserie, String nom, String type, double prix, 
                      LocalDate dateExpiration, String categorie) {
        this.code = c++;
        this.numserie = numserie;
        this.nom = nom;
        this.type = type;
        this.prix = prix;
        this.dateExpiration = dateExpiration;
        this.categorie = categorie;
        this.quantiteStock = 1;
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public long getNumserie() { return numserie; }
    public void setNumserie(long numserie) { this.numserie = numserie; }
    
    public long getCode() { return code; }
    public void setCode(long code) { this.code = code; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    
    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { 
        this.dateExpiration = dateExpiration; 
    }
    
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { 
        this.quantiteStock = quantiteStock; 
    }
    
    /**
     * Check if medication is expiring within specified days
     */
    public boolean isExpiringWithinDays(int days) {
        if (dateExpiration == null) return false;
        LocalDate limit = LocalDate.now().plusDays(days);
        return !dateExpiration.isAfter(limit);
    }
    
    /**
     * Calculate price with discount
     */
    public double calculatePriceWithDiscount(double discountPercentage) {
        return prix * (1 - discountPercentage / 100);
    }
    
    public abstract String toString();
}

