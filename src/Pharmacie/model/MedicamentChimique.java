package Pharmacie.model;

import java.time.LocalDate;

/**
 * Chemical medication implementation
 */
public class MedicamentChimique extends Medicament {
    private String constituantChimique;
    private int ageMinimum;
    
    public MedicamentChimique() {
        super();
        this.categorie = "CHIMIQUE";
    }
    
    public MedicamentChimique(long numserie, String nom, String type, double prix,
                              LocalDate dateExpiration, String constituantChimique, 
                              int ageMinimum) {
        super(numserie, nom, type, prix, dateExpiration, "CHIMIQUE");
        this.constituantChimique = constituantChimique;
        this.ageMinimum = ageMinimum;
    }
    
    // Getters and Setters
    public String getConstituantChimique() { 
        return constituantChimique; 
    }
    
    public void setConstituantChimique(String constituantChimique) { 
        this.constituantChimique = constituantChimique; 
    }
    
    public int getAgeMinimum() { 
        return ageMinimum; 
    }
    
    public void setAgeMinimum(int ageMinimum) { 
        this.ageMinimum = ageMinimum; 
    }
    
    @Override
    public double getTranche() {
        return prix * 0.8; // 20% reduction for chemical meds
    }
    
    @Override
    public String toString() {
        return String.format("Medicament Chimique [serie=%d, nom=%s, type=%s, prix=%.2f, " +
                            "constituant=%s, ageMin=%d, expiration=%s]",
                numserie, nom, type, prix, constituantChimique, ageMinimum, dateExpiration);
    }
    
    /**
     * Convert to database-ready format
     */
    public Object[] toDataArray() {
        return new Object[]{numserie, code, nom, type, "CHIMIQUE", prix, 
                          dateExpiration, quantiteStock, constituantChimique, ageMinimum};
    }
}

