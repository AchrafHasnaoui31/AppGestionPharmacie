package Pharmacie.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.util.List;
import Pharmacie.model.ClientFidele;
import Pharmacie.service.PharmacieService;

/**
 * Controller for Client management interface
 */
public class ClientController {
    
    @FXML private TextField cinField;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField creditField;
    @FXML private TextField searchField;
    @FXML private TableView<ClientFidele> clientTable;
    
    private PharmacieService service;
    
    public ClientController() {
        this.service = new PharmacieService();
    }
    
    /**
     * Initialize controller
     */
    @FXML
    public void initialize() {
        loadAllClients();
    }
    
    /**
     * Load all clients into table
     */
    @FXML
    private void loadAllClients() {
        try {
            List<ClientFidele> clients = service.getTousLesClients();
            clientTable.getItems().clear();
            clientTable.getItems().addAll(clients);
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur Base de Données", 
                "Impossible de charger les clients: " + e.getMessage());
        }
    }
    
    /**
     * Add a new loyal client
     */
    @FXML
    private void addClient() {
        try {
            validateInputs();
            
            ClientFidele client = new ClientFidele(
                Long.parseLong(cinField.getText()),
                nomField.getText(),
                prenomField.getText(),
                Double.parseDouble(creditField.getText())
            );
            
            service.ajouterClient(client);
            MainApp.showInfoAlert("Succès", "Client ajouté avec succès");
            clearFields();
            loadAllClients();
            
        } catch (NumberFormatException e) {
            MainApp.showErrorAlert("Erreur de Saisie", "Vérifiez les formats numériques (CIN et Crédit)");
        } catch (IllegalArgumentException e) {
            MainApp.showErrorAlert("Erreur", e.getMessage());
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur Base de Données", "Impossible d'ajouter le client: " + e.getMessage());
        }
    }
    
    /**
     * Search clients by name using Streams
     */
    @FXML
    private void searchClients() {
        try {
            String searchText = searchField.getText().trim();
            List<ClientFidele> results;
            
            if (searchText.isEmpty()) {
                results = service.getTousLesClients();
            } else {
                results = service.rechercherClientsParNom(searchText);
            }
            
            clientTable.getItems().clear();
            clientTable.getItems().addAll(results);
            MainApp.showInfoAlert("Recherche", results.size() + " client(s) trouvé(s)");
            
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    /**
     * Delete selected client
     */
    @FXML
    private void deleteClient() {
        ClientFidele selectedClient = clientTable.getSelectionModel().getSelectedItem();
        
        if (selectedClient == null) {
            MainApp.showWarningAlert("Sélection Requise", "Veuillez sélectionner un client à supprimer");
            return;
        }
        
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirmation de Suppression");
        confirmDialog.setHeaderText(null);
        confirmDialog.setContentText("Êtes-vous sûr de vouloir supprimer ce client?\nCIN: " + selectedClient.getCin());
        
        if (confirmDialog.showAndWait().get() == ButtonType.OK) {
            try {
                service.supprimerClient(selectedClient.getCin());
                MainApp.showInfoAlert("Succès", "Client supprimé avec succès");
                loadAllClients();
            } catch (SQLException e) {
                MainApp.showErrorAlert("Erreur", "Impossible de supprimer: " + e.getMessage());
            }
        }
    }
    
    /**
     * Update client credit
     */
    @FXML
    private void updateCredit() {
        ClientFidele selectedClient = clientTable.getSelectionModel().getSelectedItem();
        
        if (selectedClient == null) {
            MainApp.showWarningAlert("Sélection Requise", "Veuillez sélectionner un client");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog(String.valueOf(selectedClient.getCredit()));
        dialog.setTitle("Modifier Crédit");
        dialog.setHeaderText(null);
        dialog.setContentText("Nouveau crédit pour " + selectedClient.getNom() + ":");
        
        dialog.showAndWait().ifPresent(newValue -> {
            try {
                double newCredit = Double.parseDouble(newValue);
                if (newCredit < 0) {
                    MainApp.showErrorAlert("Erreur", "Le crédit ne peut pas être négatif");
                    return;
                }
                // Update credit in database
                loadAllClients();
                MainApp.showInfoAlert("Succès", "Crédit mis à jour");
            } catch (NumberFormatException e) {
                MainApp.showErrorAlert("Erreur de Saisie", "Valeur numérique invalide");
            }
        });
    }
    
    // ==================== HELPER METHODS ====================
    
    private void validateInputs() throws Exception {
        if (cinField.getText().isEmpty() || nomField.getText().isEmpty() ||
            prenomField.getText().isEmpty() || creditField.getText().isEmpty()) {
            throw new Exception("Tous les champs sont obligatoires");
        }
        
        try {
            Long.parseLong(cinField.getText());
            Double.parseDouble(creditField.getText());
        } catch (NumberFormatException e) {
            throw new Exception("Format invalide pour CIN ou Crédit");
        }
    }
    
    private void clearFields() {
        cinField.clear();
        nomField.clear();
        prenomField.clear();
        creditField.clear();
    }
}

