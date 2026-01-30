package Pharmacie;

import java.time.LocalDate;

public class MedicamentChimique extends Medicament {
    private String constituantChimique;
    private int ageMinimum;

    public MedicamentChimique(String nom, String type, double prix, long serie, LocalDate dateExpiration, String constituantChimique, int ageMinimum) {
        super(nom, type, prix, serie, dateExpiration);
        this.constituantChimique = constituantChimique;
        this.ageMinimum = ageMinimum;
    }

    @Override
    public String toString() {
        return String.format("Medicament Chimique - serie: %d nom: %s type: %s prix: %.2f constituant: %s age min: %d expiration: %s\n",
                numserie, nom, type, prix, constituantChimique, ageMinimum, dateExpiration);
    }

    @Override
    public double getTranche() {
        return prix * 0.8; // 20% reduction
    }

    // Getters and setters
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
}
