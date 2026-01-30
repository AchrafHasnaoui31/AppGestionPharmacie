package Pharmacie;

import java.time.LocalDate;

public class MedicamentHomeopathique extends Medicament {
    private String plante;

    public MedicamentHomeopathique(String nom, String type, double prix, long serie, LocalDate dateExpiration, String plante) {
        super(nom, type, prix, serie, dateExpiration);
        this.plante = plante;
    }

    @Override
    public String toString() {
        return String.format("Medicament Homeopathique - serie: %d nom: %s type: %s prix: %.2f plante: %s expiration: %s\n",
                numserie, nom, type, prix, plante, dateExpiration);
    }

    @Override
    public double getTranche() {
        return prix * 0.9; // 10% reduction
    }

    // Getters and setters
    public String getPlante() {
        return plante;
    }

    public void setPlante(String plante) {
        this.plante = plante;
    }
}
