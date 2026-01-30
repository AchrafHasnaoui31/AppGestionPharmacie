package Pharmacie;
import java.util.*;

public class Etagere {
	int nb_med;
	int ct;
	Medicament [] tab_med;
	ArrayList<Medicament> list_med;
	
	public Etagere(int n) {
		this.nb_med = n;
		this.ct=0;
		this.tab_med= new Medicament[nb_med];
		this.list_med= new ArrayList<>();}
	
	public int  nombre_medicament()
	{
		//System.out.printf("la taille maximale de l etager est : %d%n",this.nb_med);
		return ct;
		
		
	}
	public void ajouter(Medicament m)
	{
		if (ct<nb_med)
		{
			tab_med[ct]=m;
			list_med.add(m);
			ct++;
		}
		else
			System.out.println("Desolee,l etagere est plein");
		
	}
	public Medicament getmedicamenttab(int p)
	{
		if (ct>p && p>=1)
		{
			return tab_med[p-1];
		}
		System.out.println("l etagere est vide ");
		return null;
			
			
	}
	
	public Medicament getmedicamentlist(int p)
	{
		if (ct>p && p>=1)
		{
			return list_med.get(p-1);
		}
		System.out.println("l etagere est vide ");
		return null;
			
			
	}
	
	
	public int cherchertab( String nom,String type)
	{
		for (int i=0;i<ct;i++)
		{
			if( (tab_med[i].nom.compareTo(nom)==0 )&& (tab_med[i].type.compareTo(type)==0))
			{
				return  i+1;
			}
		}
		System.out.println("le medicament n existe pas ");
		return -1;
		
	}
	
	
	public int chercherlist(String nom,String type)
	{
		for (int i=0;i<ct;i++)
		{
			if( list_med.get(i).nom.compareTo(nom)==0 && list_med.get(i).type.compareTo(type)==0)
			{
				return  i+1;
			}
		}
		System.out.println("le medicament n existe pas ");
		return 0;	
	}
	
	public  Medicament enlevermed(int p)
	{
		if (p>0 && p<ct)
			
		{
			for (int i=p;i<ct;i++)
			tab_med[i-1]=tab_med[i];
			tab_med[ct-1]=null;
			ct--;
		
		System.out.println("un medicament est enlevé avec success");
		return list_med.remove(p-1);  }
		else 
			System.out.println("Erreur medicament non enlevé");
			return null;}
		
		
	
	public Medicament enlevermed(String nom,String type)
	{
		int t=this.cherchertab(nom, type);
		return this.enlevermed(t);
		
	}
	
	public  String toString()
	{	String s="";
		for (int i=0;i<this.ct;i++)
		{
			s+=String.format("medicament numero %d : %s //",i+1,tab_med[i].toString());
		}
		return s;
	}
	
	
	
	
	
		
	
	
	
	
	

}
