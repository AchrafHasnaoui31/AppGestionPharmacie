package Pharmacie.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import Pharmacie.model.Medicament;
import Pharmacie.model.MedicamentChimique;
import Pharmacie.model.MedicamentHomeopathique;
import Pharmacie.service.PharmacieService;
import Pharmacie.util.Errorcredit;

/**
 * Controller for Medication management interface
 */
public class MedicamentController {
    
    @FXML private TextField searchField;
    @FXML private TextField nomField;
    @FXML private TextField typeField;
    @FXML private TextField categorieField;
    @FXML private TextField prixField;
    @FXML private TextField serieField;
    @FXML private TextField dateExpField;
    @FXML private TextField searchNomField;
    @FXML private TextField searchPrefixField;
    @FXML private TextField searchCatField;
    @FXML private TableView<Medicament> medicamentTable;
    @FXML private TableView<Medicament> searchResultTable;
    @FXML private TableView<Medicament> expiringTable;
    
    private PharmacieService service;
    
    public MedicamentController() {
        this.service = new PharmacieService();
    }
    
    /**
     * Initialize controller
     */
    @FXML
    public void initialize() {
        loadAllMedicaments();
    }
    
    /**
     * Load all medications into table
     */
    @FXML
    private void loadAllMedicaments() {
        try {
            List<Medicament> medications = service.getTousLesMedicaments();
            populateTable(medicamentTable, medications);
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur Base de Données", 
                "Impossible de charger les médicaments: " + e.getMessage());
        }
    }
    
    /**
     * Search medications by various criteria using Streams
     */
    @FXML
    private void searchMedicaments() {
        try {
            String searchText = searchField.getText().trim();
            List<Medicament> results;
            
            if (searchText.isEmpty()) {
                results = service.getTousLesMedicaments();
            } else {
                // Try searching by name first, then by first letters
                results = service.rechercherMedicamentsParNom(searchText);
                if (results.isEmpty()) {
                    results = service.rechercherMedicamentsParPremieresLettres(searchText);
                }
            }
            
            populateTable(medicamentTable, results);
            MainApp.showInfoAlert("Recherche", results.size() + " médicament(s) trouvé(s)");
            
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    /**
     * Add a chemical medication
     */
    @FXML
    private void addChimique(ActionEvent event) {
        try {
            validateInputs();
            
            MedicamentChimique med = new MedicamentChimique(
                Long.parseLong(serieField.getText()),
                nomField.getText(),
                typeField.getText(),
                Double.parseDouble(prixField.getText()),
                LocalDate.parse(dateExpField.getText()),
                "", // constituant chimique
                0   // age minimum
            );
            
            service.ajouterMedicamentChimique(med);
            MainApp.showInfoAlert("Succès", "Médicament chimique ajouté avec succès");
            clearFields();
            loadAllMedicaments();
            
        } catch (NumberFormatException e) {
            MainApp.showErrorAlert("Erreur de Saisie", "Vérifiez les formats numériques");
        } catch (Exception e) {
            MainApp.showErrorAlert("Erreur", "Impossible d'ajouter: " + e.getMessage());
        }
    }
    
    /**
     * Add a homeopathic medication
     */
    @FXML
    private void addHomeopathique(ActionEvent event) {
        try {
            validateInputs();
            
            MedicamentHomeopathique med = new MedicamentHomeopathique(
                Long.parseLong(serieField.getText()),
                nomField.getText(),
                typeField.getText(),
                Double.parseDouble(prixField.getText()),
                LocalDate.parse(dateExpField.getText()),
                ""  // plante source
            );
            
            service.ajouterMedicamentHomeopathique(med);
            MainApp.showInfoAlert("Succès", "Médicament homeopathique ajouté avec succès");
            clearFields();
            loadAllMedicaments();
            
        } catch (NumberFormatException e) {
            MainApp.showErrorAlert("Erreur de Saisie", "Vérifiez les formats numériques");
        } catch (Exception e) {
            MainApp.showErrorAlert("Erreur", "Impossible d'ajouter: " + e.getMessage());
        }
    }
    
    /**
     * Advanced search using Streams
     */
    @FXML
    private void advancedSearch() {
        try {
            String nom = searchNomField.getText().trim();
            String prefix = searchPrefixField.getText().trim();
            String categorie = searchCatField.getText().trim();
            
            List<Medicament> results;
            
            // Determine search type based on filled fields
            if (!nom.isEmpty()) {
                results = service.rechercherMedicamentsParNom(nom);
            } else if (!prefix.isEmpty()) {
                results = service.rechercherMedicamentsParPremieresLettres(prefix);
            } else if (!categorie.isEmpty()) {
                results = service.rechercherMedicamentsParCategorie(categorie);
            } else {
                results = service.getTousLesMedicaments();
            }
            
            populateTable(searchResultTable, results);
            MainApp.showInfoAlert("Recherche Avancée", results.size() + " résultat(s) trouvé(s)");
            
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    /**
     * Show expiring medications with 30% discount
     */
    @FXML
    private void showExpiringWithDiscount() {
        try {
            List<Medicament> expiring = service.getMedicamentsAvecRemise30Pourcent();
            populateExpiringTable(expiring);
            MainApp.showInfoAlert("Médicaments Expirants", 
                expiring.size() + " médicament(s) expirant bientôt avec 30% de remise");
            
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    // ==================== HELPER METHODS ====================
    
    private void validateInputs() throws Exception {
        if (nomField.getText().isEmpty() || typeField.getText().isEmpty() ||
            prixField.getText().isEmpty() || serieField.getText().isEmpty() ||
            dateExpField.getText().isEmpty()) {
            throw new Exception("Tous les champs sont obligatoires");
        }
        
        try {
            Double.parseDouble(prixField.getText());
            Long.parseLong(serieField.getText());
            LocalDate.parse(dateExpField.getText());
        } catch (NumberFormatException e) {
            throw new Exception("Format numérique invalide");
        }
    }
    
    private void clearFields() {
        nomField.clear();
        typeField.clear();
        categorieField.clear();
        prixField.clear();
        serieField.clear();
        dateExpField.clear();
    }
    
    private void populateTable(TableView<Medicament> table, List<Medicament> medications) {
        table.getItems().clear();
        table.getItems().addAll(medications);
    }
    
    private void populateExpiringTable(List<Medicament> medications) {
        expiringTable.getItems().clear();
        expiringTable.getItems().addAll(medications);
    }
}

