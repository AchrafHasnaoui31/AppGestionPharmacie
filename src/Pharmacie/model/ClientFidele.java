package Pharmacie.model;

/**
 * Client Fidele (Loyal Customer) entity class
 */
public class ClientFidele {
    private long cin;
    private String nom;
    private String prenom;
    private double credit;
    private int pointsFidelite;
    private String dateInscription;
    
    public ClientFidele() {}
    
    public ClientFidele(long cin, String nom, String prenom, double credit) {
        this.cin = cin;
        this.nom = nom;
        this.prenom = prenom;
        this.credit = credit;
        this.pointsFidelite = 0;
    }
    
    // Getters and Setters
    public long getCin() { 
        return cin; 
    }
    
    public void setCin(long cin) { 
        this.cin = cin; 
    }
    
    public String getNom() { 
        return nom; 
    }
    
    public void setNom(String nom) { 
        this.nom = nom; 
    }
    
    public String getPrenom() { 
        return prenom; 
    }
    
    public void setPrenom(String prenom) { 
        this.prenom = prenom; 
    }
    
    public double getCredit() { 
        return credit; 
    }
    
    public void setCredit(double credit) { 
        this.credit = credit; 
    }
    
    public int getPointsFidelite() { 
        return pointsFidelite; 
    }
    
    public void setPointsFidelite(int pointsFidelite) { 
        this.pointsFidelite = pointsFidelite; 
    }
    
    public String getDateInscription() { 
        return dateInscription; 
    }
    
    public void setDateInscription(String dateInscription) { 
        this.dateInscription = dateInscription; 
    }
    
    /**
     * Add purchase amount to credit
     */
    public void addCredit(double amount) {
        this.credit += amount;
    }
    
    /**
     * Use credit for purchase
     * @return true if sufficient credit available
     */
    public boolean useCredit(double amount) {
        if (this.credit >= amount) {
            this.credit -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * Add loyalty points
     */
    public void addPoints(int points) {
        this.pointsFidelite += points;
    }
    
    @Override
    public String toString() {
        return String.format("ClientFidele [CIN=%d, nom=%s, prenom=%s, credit=%.2f, points=%d]",
                cin, nom, prenom, credit, pointsFidelite);
    }
    
    /**
     * Convert to database-ready array
     */
    public Object[] toDataArray() {
        return new Object[]{cin, nom, prenom, credit, pointsFidelite};
    }
}

