package Pharmacie;
import java.util.*;
import java.time.LocalDate;

public class Pharmaciee {
	private ArrayList<Medicament> listmeds;
	private ArrayList<ClientFidele> listclients;
	private HashMap<Long,Integer> mapMedicaments;
	private HashMap<Long, Double> mapClientsFideles;

	public Pharmaciee() {

		this.listmeds = new ArrayList<Medicament>();
		this.listclients = new ArrayList<ClientFidele>();
		this.mapMedicaments = new HashMap<Long,Integer>();
		this.mapClientsFideles=new HashMap<Long, Double>();
	}
	public void ajouterMedicament(Medicament m)
	{
		this.listmeds.add(m);
		if(this.mapMedicaments.containsKey(m.numserie))
		this.mapMedicaments.put(m.numserie,mapMedicaments.get(m.numserie)+1 );
		else
		this.mapMedicaments.put(m.numserie,1);

	}

	 public Medicament rechercheMed(String nomMed)
	 {
		 for (int i=0;i<this.listmeds.size();i++)
			 {if (this.listmeds.get(i).nom.equals(nomMed))
				 return this.listmeds.get(i);}
		 return null;

	 }
	public void supprimerMedicament(String nomMedicament)
	{
		Medicament  m =this.rechercheMed(nomMedicament);
			if (m!=null)
				{this.listmeds.remove(m);
				if (this.mapMedicaments.containsKey(m.numserie))

				{this.mapMedicaments.put(m.numserie,(this.mapMedicaments.get(m.numserie)-1));}
				}

		}

	public int nombreMedicamentstotale()
	{
		return this.listmeds.size();
	}

	public double achatMedicament(ClientFidele c,Medicament m)
	{	if (this.rechercheMed(m.nom)!=null) {
		this.listclients.add(c);
		this.supprimerMedicament(m.nom);
		if (this.mapClientsFideles.containsKey(c.cin))
			this.mapClientsFideles.put(c.cin, this.mapClientsFideles.get(c.cin)+m.prix);
		else
			{this.mapClientsFideles.put(c.cin,m.prix);
		return m.prix;}
		}
	return 0;
	}
	
	public double achatMedicamentcredit(ClientFidele c,Medicament m) throws Errorcredit
	{
		if (this.rechercheMed(m.nom)!=null && c.credit-m.prix>0) {
			this.listclients.add(c);
			this.supprimerMedicament(m.nom);
			c.credit-=m.prix;
			if (this.mapClientsFideles.containsKey(c.cin))
				this.mapClientsFideles.put(c.cin, this.mapClientsFideles.get(c.cin)+m.prix);
			else
				{this.mapClientsFideles.put(c.cin,m.prix);
			return m.prix;}
			}
		else 
			throw new Errorcredit("vous avez depasser le montant de credit maximal");
		return 0;
		
	}

	public double achatMedicament(String nomMedicament,long cin)
	{Medicament m=this.rechercheMed(nomMedicament);
	if (m!=null) {
		this.supprimerMedicament(nomMedicament);
		if (this.mapClientsFideles.containsKey(cin))
			{if (this.mapClientsFideles.get(cin)>=100)
				{this.mapClientsFideles.put(cin, 0.0);return m.prix*0.85;}


		else
		{ if((this.mapClientsFideles.get(cin)<100))
			{this.mapClientsFideles.put(cin, this.mapClientsFideles.get(cin)+m.prix);
;
		return m.prix;}

		}
			}
		else {this.mapClientsFideles.put(cin,m.prix);
		return m.prix;}



	}
	return 0;
	}

	public ArrayList<Medicament> getListeMedicament() {

        return this.listmeds;
    }

	public HashMap<Long, Double>  getMapClientsFideles() {

	    return this.mapClientsFideles;
	}


	 public HashMap<Long, Integer> getMapMedicaments (){

	        return this.mapMedicaments;
	    }

	public double calculerPrixFidele(ArrayList<Vendable> achats) {
		double total = 0.0;
		for (Vendable v : achats) {
			total += v.getTranche();
		}
		return total;
	}

	public void listerMedicamentsHomeo(ArrayList<Vendable> vendables) {
		for (Vendable v : vendables) {
			if (v instanceof MedicamentHomeopathique) {
				System.out.println(v.toString());
			}
		}
	}

	public void afficherMedicamentsARisque(ArrayList<Vendable> vendables) {
		LocalDate deuxMoisPlusTard = LocalDate.now().plusMonths(2);
		for (Vendable v : vendables) {
			if (v instanceof Medicament) {
				Medicament m = (Medicament) v;
				if (m.getDateExpiration().isBefore(deuxMoisPlusTard)) {
					System.out.println(m.toString());
				}
			}
		}
	}

}
	
	
	

