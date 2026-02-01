package Pharmacie.service;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import Pharmacie.database.DBConnection;
import Pharmacie.model.*;
import Pharmacie.repository.*;
import Pharmacie.util.Errorcredit;

/**
 * Service class for Pharmacy business logic
 * Implements all required operations using Streams
 */
public class PharmacieService {
    private MedicamentRepository medicamentRepo;
    private ClientFideleRepository clientRepo;
    private AppareilMedicalRepository appareilRepo;
    
    public PharmacieService() {
        this.medicamentRepo = new MedicamentRepository();
        this.clientRepo = new ClientFideleRepository();
        this.appareilRepo = new AppareilMedicalRepository();
    }
    
    // ==================== MEDICATION OPERATIONS ====================
    
    /**
     * Add a chemical medication
     */
    public void ajouterMedicamentChimique(MedicamentChimique m) throws SQLException {
        medicamentRepo.addMedicamentChimique(m);
    }
    
    /**
     * Add a homeopathic medication
     */
    public void ajouterMedicamentHomeopathique(MedicamentHomeopathique m) throws SQLException {
        medicamentRepo.addMedicamentHomeopathique(m);
    }
    
    /**
     * Delete medication by serial number
     */
    public void supprimerMedicament(long numserie) throws SQLException {
        medicamentRepo.deleteMedicamentBySerie(numserie);
    }
    
    /**
     * Search medications by name using Streams
     */
    public List<Medicament> rechercherMedicamentsParNom(String nom) throws SQLException {
        return medicamentRepo.searchByNom(nom);
    }
    
    /**
     * Search medications by category using Streams
     */
    public List<Medicament> rechercherMedicamentsParCategorie(String categorie) throws SQLException {
        return medicamentRepo.searchByCategorie(categorie);
    }
    
    /**
     * Search medications by first letters using Streams
     */
    public List<Medicament> rechercherMedicamentsParPremieresLettres(String lettres) throws SQLException {
        return medicamentRepo.searchByFirstLetters(lettres);
    }
    
    /**
     * Get all medications
     */
    public List<Medicament> getTousLesMedicaments() throws SQLException {
        return medicamentRepo.getAllMedicaments();
    }
    
    // ==================== CLIENT OPERATIONS ====================
    
    /**
     * Add a new loyal client
     */
    public void ajouterClient(ClientFidele client) throws SQLException {
        clientRepo.addClient(client);
    }
    
    /**
     * Delete client by CIN
     */
    public void supprimerClient(long cin) throws SQLException {
        clientRepo.deleteClient(cin);
    }
    
    /**
     * Search clients by name using Streams
     */
    public List<ClientFidele> rechercherClientsParNom(String nom) throws SQLException {
        return clientRepo.searchByNom(nom);
    }
    
    /**
     * Get all clients
     */
    public List<ClientFidele> getTousLesClients() throws SQLException {
        return clientRepo.getAllClients();
    }
    
    // ==================== PURCHASE OPERATIONS ====================
    
    /**
     * Purchase a medication with credit
     * @param cin Client CIN
     * @param medication Medication to purchase
     * @return Purchase amount or 0 if failed
     * @throws Errorcredit if insufficient credit
     */
    public double acheterMedicamentCredit(long cin, Medicament medication) 
            throws SQLException, Errorcredit {
        
        ClientFidele client = clientRepo.getClientByCin(cin);
        
        if (client == null) {
            throw new IllegalArgumentException("Client non trouvé");
        }
        
        if (client.getCredit() < medication.getPrix()) {
            throw new Errorcredit("Crédit insuffisant. Solde actuel: " + client.getCredit());
        }
        
        // Process purchase
        clientRepo.useCredit(cin, medication.getPrix());
        
        // Add loyalty points (1 point per 10 DH)
        int points = (int) (medication.getPrix() / 10);
        clientRepo.addPoints(cin, points);
        
        // Remove from stock
        medicamentRepo.deleteMedicamentBySerie(medication.getNumserie());
        
        return medication.getPrix();
    }
    
    /**
     * Purchase with payment facilities (tranches)
     * @param cin Client CIN
     * @param vendable Item to purchase
     * @param nombreTranches Number of payment tranches
     * @return Amount per tranche
     */
    public double acheterAvecFacilitesPaiement(long cin, Vendable vendable, int nombreTranches) 
            throws SQLException {
        
        double total = vendable.getTranche();
        double montantTranche = total / nombreTranches;
        
        // Add first tranche to client credit usage
        ClientFidele client = clientRepo.getClientByCin(cin);
        if (client != null) {
            clientRepo.useCredit(cin, montantTranche);
        }
        
        return montantTranche;
    }
    
    /**
     * Regular purchase (cash/card)
     */
    public double acheterMedicamentEspeces(long cin, Medicament medication) throws SQLException {
        // Add loyalty points
        int points = (int) (medication.getPrix() / 10);
        clientRepo.addPoints(cin, points);
        
        // Remove from stock
        medicamentRepo.deleteMedicamentBySerie(medication.getNumserie());
        
        return medication.getPrix();
    }
    
    // ==================== EXPIRING MEDICATIONS WITH DISCOUNT ====================
    
    /**
     * Find medications expiring within 1 month using Streams
     */
    public List<Medicament> trouverMedicamentsExpirantDansUnMois() throws SQLException {
        return medicamentRepo.findExpiringWithinDays(30);
    }
    
    /**
     * Get expiring medications with 30% discount applied
     * Uses Streams to apply transformation
     */
    public List<Medicament> getMedicamentsAvecRemise30Pourcent() throws SQLException {
        return medicamentRepo.getAllMedicaments().stream()
                .filter(m -> m.isExpiringWithinDays(30))
                .map(m -> {
                    // Apply 30% discount
                    Medicament discounted = copyMedicament(m);
                    discounted.setPrix(m.getPrix() * 0.7);
                    return discounted;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Calculate discount price for expiring medication
     */
    public double calculerPrixApresRemise(Medicament medication) {
        if (medication.isExpiringWithinDays(30)) {
            return medication.getPrix() * 0.7;
        }
        return medication.getPrix();
    }
    
    // ==================== MEDICAL DEVICE OPERATIONS ====================
    
    /**
     * Add a medical device
     */
    public void ajouterAppareilMedical(AppareilMedical app) throws SQLException {
        appareilRepo.addAppareil(app);
    }
    
    /**
     * Get all medical devices
     */
    public List<AppareilMedical> getTousLesAppareils() throws SQLException {
        return appareilRepo.getAllAppareils();
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Create a copy of medication for discount application
     */
    private Medicament copyMedicament(Medicament original) {
        if (original instanceof MedicamentChimique) {
            MedicamentChimique copy = new MedicamentChimique();
            copy.setId(original.getId());
            copy.setNumserie(original.getNumserie());
            copy.setCode(original.getCode());
            copy.setNom(original.getNom());
            copy.setType(original.getType());
            copy.setPrix(original.getPrix());
            copy.setDateExpiration(original.getDateExpiration());
            copy.setQuantiteStock(original.getQuantiteStock());
            copy.setCategorie(original.getCategorie());
            return copy;
        } else if (original instanceof MedicamentHomeopathique) {
            MedicamentHomeopathique copy = new MedicamentHomeopathique();
            copy.setId(original.getId());
            copy.setNumserie(original.getNumserie());
            copy.setCode(original.getCode());
            copy.setNom(original.getNom());
            copy.setType(original.getType());
            copy.setPrix(original.getPrix());
            copy.setDateExpiration(original.getDateExpiration());
            copy.setQuantiteStock(original.getQuantiteStock());
            copy.setCategorie(original.getCategorie());
            return copy;
        }
        return original;
    }
}

