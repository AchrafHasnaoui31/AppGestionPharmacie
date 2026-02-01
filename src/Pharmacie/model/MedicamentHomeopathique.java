package Pharmacie.model;

import java.time.LocalDate;

/**
 * Homeopathic medication implementation
 */
public class MedicamentHomeopathique extends Medicament {
    private String planteSource;
    
    public MedicamentHomeopathique() {
        super();
        this.categorie = "HOMEOPATHIQUE";
    }
    
    public MedicamentHomeopathique(long numserie, String nom, String type, double prix,
                                   LocalDate dateExpiration, String planteSource) {
        super(numserie, nom, type, prix, dateExpiration, "HOMEOPATHIQUE");
        this.planteSource = planteSource;
    }
    
    // Getters and Setters
    public String getPlanteSource() { 
        return planteSource; 
    }
    
    public void setPlanteSource(String planteSource) { 
        this.planteSource = planteSource; 
    }
    
    @Override
    public double getTranche() {
        return prix * 0.9; // 10% reduction for homeopathic meds
    }
    
    @Override
    public String toString() {
        return String.format("Medicament Homeopathique [serie=%d, nom=%s, type=%s, prix=%.2f, " +
                            "plante=%s, expiration=%s]",
                numserie, nom, type, prix, planteSource, dateExpiration);
    }
    
    /**
     * Convert to database-ready format
     */
    public Object[] toDataArray() {
        return new Object[]{numserie, code, nom, type, "HOMEOPATHIQUE", prix, 
                          dateExpiration, quantiteStock, planteSource};
    }
}

