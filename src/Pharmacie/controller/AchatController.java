package Pharmacie.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import java.sql.SQLException;
import Pharmacie.model.Medicament;
import Pharmacie.model.ClientFidele;
import Pharmacie.model.Vendable;
import Pharmacie.service.PharmacieService;
import Pharmacie.util.Errorcredit;

/**
 * Controller for Purchase (Achat) management
 */
public class AchatController {
    
    @FXML private TextField cinClientField;
    @FXML private TextField serieMedicamentField;
    @FXML private ChoiceBox<String> modePaiementChoice;
    @FXML private ChoiceBox<Integer> nombreTranchesChoice;
    @FXML private Label montantLabel;
    @FXML private Label montantTrancheLabel;
    @FXML private Label messageLabel;
    
    private PharmacieService service;
    private Medicament medicationToBuy;
    private ClientFidele client;
    
    public AchatController() {
        this.service = new PharmacieService();
    }
    
    /**
     * Initialize controller
     */
    @FXML
    public void initialize() {
        // Initialize payment mode choices
        modePaiementChoice.getItems().addAll(
            "Espèces",
            "Carte Bancaire",
            "Crédit Pharmacie"
        );
        modePaiementChoice.setValue("Espèces");
        
        // Initialize tranches choices for payment facilities
        nombreTranchesChoice.getItems().addAll(1, 2, 3);
        nombreTranchesChoice.setValue(1);
        
        messageLabel.setText("");
        montantLabel.setText("0.00 DH");
        montantTrancheLabel.setText("0.00 DH");
    }
    
    /**
     * Verify client exists
     */
    @FXML
    private void verifierClient(ActionEvent event) {
        try {
            long cin = Long.parseLong(cinClientField.getText());
            client = service.getTousLesClients().stream()
                .filter(c -> c.getCin() == cin)
                .findFirst()
                .orElse(null);
            
            if (client != null) {
                messageLabel.setText("Client trouvé: " + client.getNom() + " " + client.getPrenom() + 
                                   " | Crédit: " + client.getCredit() + " DH");
                messageLabel.setStyle("-fx-text-fill: green;");
            } else {
                messageLabel.setText("Client non trouvé!");
                messageLabel.setStyle("-fx-text-fill: red;");
                client = null;
            }
            
        } catch (NumberFormatException e) {
            messageLabel.setText("CIN invalide!");
            messageLabel.setStyle("-fx-text-fill: red;");
        } catch (SQLException e) {
            messageLabel.setText("Erreur de base de données: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
    
    /**
     * Verify medication and show price
     */
    @FXML
    private void verifierMedicament(ActionEvent event) {
        try {
            long serie = Long.parseLong(serieMedicamentField.getText());
            
            medicationToBuy = service.getTousLesMedicaments().stream()
                .filter(m -> m.getNumserie() == serie)
                .findFirst()
                .orElse(null);
            
            if (medicationToBuy != null) {
                double price = medicationToBuy.getPrix();
                montantLabel.setText(String.format("%.2f DH", price));
                
                // Calculate tranche if applicable
                int tranches = nombreTranchesChoice.getValue();
                double pricePerTranche = medicationToBuy.getTranche() / tranches;
                montantTrancheLabel.setText(String.format("%.2f DH par tranche", pricePerTranche));
                
                messageLabel.setText("Médicament trouvé: " + medicationToBuy.getNom());
                messageLabel.setStyle("-fx-text-fill: green;");
            } else {
                messageLabel.setText("Médicament non trouvé!");
                messageLabel.setStyle("-fx-text-fill: red;");
                medicationToBuy = null;
                montantLabel.setText("0.00 DH");
            }
            
        } catch (NumberFormatException e) {
            messageLabel.setText("Numéro de série invalide!");
            messageLabel.setStyle("-fx-text-fill: red;");
        } catch (SQLException e) {
            messageLabel.setText("Erreur de base de données: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
    
    /**
     * Process the purchase
     */
    @FXML
    private void effectuerAchat(ActionEvent event) {
        if (client == null) {
            MainApp.showErrorAlert("Erreur", "Veuillez d'abord vérifier le client");
            return;
        }
        
        if (medicationToBuy == null) {
            MainApp.showErrorAlert("Erreur", "Veuillez d'abord vérifier le médicament");
            return;
        }
        
        String modePaiement = modePaiementChoice.getValue();
        int nombreTranches = nombreTranchesChoice.getValue();
        
        try {
            double montant;
            
            switch (modePaiement) {
                case "Crédit Pharmacie":
                    // Purchase with credit - throws exception if insufficient
                    montant = service.acheterMedicamentCredit(client.getCin(), medicationToBuy);
                    MainApp.showInfoAlert("Achat Réussi", 
                        String.format("Achat effectué avec crédit!\nMontant: %.2f DH\nNouveau crédit: %.2f DH",
                        montant, client.getCredit() - montant));
                    break;
                    
                case "Carte Bancaire":
                    // Purchase with card (could integrate payment gateway)
                    montant = service.acheterMedicamentEspeces(client.getCin(), medicationToBuy);
                    MainApp.showInfoAlert("Achat Réussi", 
                        String.format("Achat effectué par carte!\nMontant: %.2f DH", montant));
                    break;
                    
                default: // Espèces
                    // Purchase with cash
                    montant = service.acheterMedicamentEspeces(client.getCin(), medicationToBuy);
                    MainApp.showInfoAlert("Achat Réussi", 
                        String.format("Achat effectué en espèces!\nMontant: %.2f DH", montant));
                    break;
            }
            
            // Reset form after successful purchase
            resetForm();
            
        } catch (Errorcredit e) {
            MainApp.showErrorAlert("Crédit Insuffisant", e.getMessage());
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur Base de Données", "Erreur lors de l'achat: " + e.getMessage());
        }
    }
    
    /**
     * Purchase with payment facilities (facilités de paiement)
     */
    @FXML
    private void achatAvecFacilites(ActionEvent event) {
        if (client == null || medicationToBuy == null) {
            MainApp.showErrorAlert("Erreur", "Vérifiez d'abord le client et le médicament");
            return;
        }
        
        try {
            int tranches = nombreTranchesChoice.getValue();
            double montantParTranche = service.acheterAvecFacilitesPaiement(
                client.getCin(), medicationToBuy, tranches);
            
            MainApp.showInfoAlert("Achat avec Facilités", 
                String.format("Achat réussi!\n%s (%d tranches)\n%.2f DH par tranche",
                medicationToBuy.getNom(), tranches, montantParTranche));
            
            resetForm();
            
        } catch (SQLException e) {
            MainApp.showErrorAlert("Erreur", "Erreur lors du paiement échelonné: " + e.getMessage());
        }
    }
    
    private void resetForm() {
        cinClientField.clear();
        serieMedicamentField.clear();
        medicationToBuy = null;
        client = null;
        messageLabel.setText("");
        montantLabel.setText("0.00 DH");
        montantTrancheLabel.setText("0.00 DH");
    }
}

