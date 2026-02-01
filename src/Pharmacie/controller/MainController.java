package Pharmacie.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;

/**
 * Main Controller for Welcome Screen navigation
 */
public class MainController {
    
    /**
     * Navigate to medication management
     */
    @FXML
    private void showMedicamentMenu(ActionEvent event) {
        MainApp.navigateTo("view/MedicamentView.fxml", "Gestion des Médicaments");
    }
    
    /**
     * Navigate to client management
     */
    @FXML
    private void showClientMenu(ActionEvent event) {
        MainApp.navigateTo("view/ClientView.fxml", "Gestion des Clients");
    }
    
    /**
     * Navigate to purchase interface
     */
    @FXML
    private void showAchat(ActionEvent event) {
        MainApp.navigateTo("view/AchatView.fxml", "Nouvelle Vente");
    }
    
    /**
     * Navigate to expiring medications view
     */
    @FXML
    private void showExpiring(ActionEvent event) {
        MainApp.navigateTo("view/MedicamentView.fxml", "Médicaments Expirant Bientôt");
    }
    
    // Menu navigation methods
    
    @FXML
    private void showMedicamentAdd(ActionEvent event) {
        MainApp.navigateTo("view/MedicamentView.fxml", "Ajouter Médicament");
    }
    
    @FXML
    private void showMedicamentSearch(ActionEvent event) {
        MainApp.navigateTo("view/MedicamentView.fxml", "Rechercher Médicament");
    }
    
    @FXML
    private void showMedicamentList(ActionEvent event) {
        MainApp.navigateTo("view/MedicamentView.fxml", "Liste des Médicaments");
    }
    
    @FXML
    private void showClientAdd(ActionEvent event) {
        MainApp.navigateTo("view/ClientView.fxml", "Ajouter Client");
    }
    
    @FXML
    private void showClientSearch(ActionEvent event) {
        MainApp.navigateTo("view/ClientView.fxml", "Rechercher Client");
    }
    
    @FXML
    private void showClientList(ActionEvent event) {
        MainApp.navigateTo("view/ClientView.fxml", "Liste des Clients");
    }
}

