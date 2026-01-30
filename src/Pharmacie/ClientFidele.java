package Pharmacie;

public class ClientFidele {
	long cin;
	String nom;
	String prenom;
	long credit ;
	public ClientFidele(long cin, String nom, String prenom,long credit) {
		super();
		this.cin = cin;
		this.nom = nom;
		this.prenom = prenom;
		this.credit=credit;		
	}
	public String toString() {
		return "ClientFidele [cin=" + cin + ", nom=" + nom + ", prenom=" + prenom + "]";
	}
	

}
