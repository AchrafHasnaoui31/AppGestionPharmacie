package Pharmacie;

import java.time.LocalDate;

public abstract class Medicament implements Vendable {
	public static int c=1;
	long numserie;
	long  code;
	String nom;
	String type;
	double prix;
	LocalDate dateExpiration;

	public Medicament() {
		code=c;
		c++;

	}


	public Medicament(String nom, String type,double p,long serie, LocalDate dateExpiration) {
		code=c;
		c++;
		this.nom = nom;
		this.type = type;
		prix=p;
		numserie=serie;
		this.dateExpiration = dateExpiration;
	}

	public abstract String toString();

	int compare_nom( Medicament m)
	{
		return this.nom.compareTo(m.nom);
	}

	static int compare_nom (Medicament m1, Medicament m2)
	{
		return m1.nom.compareTo(m2.nom);

	}

	int compare_prix( Medicament m)
	{
		return Double.compare(this.prix, m.prix);
	}

	static int compare_prix (Medicament m1, Medicament m2)
	{
		return Double.compare(m1.prix, m2.prix);

	}

	 public static void triParPrix(Medicament[] arr) {
	        int n = arr.length;
	        for (int i = 0; i < n - 1; i++) {
	            for (int j = 0; j < n - i - 1; j++) {
	                if (compare_prix(arr[j], arr[j + 1]) > 0) {
	                    Medicament temp = arr[j];
	                    arr[j] = arr[j + 1];
	                    arr[j + 1] = temp;
	                }
	            }
	        }
	    }

	public LocalDate getDateExpiration() {
		return dateExpiration;
	}

	public void setDateExpiration(LocalDate dateExpiration) {
		this.dateExpiration = dateExpiration;
	}

}
