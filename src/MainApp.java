package Pharmacie.controller;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import Pharmacie.database.DBConnection;

/**
 * Main JavaFX Application class for Pharmacie Management
 * SQLite Database Support
 */
public class MainApp extends Application {
    
    private static Stage primaryStage;
    
    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Gestion de Pharmacie");
        
        try {
            // Initialize database
            initializeDatabase();
            
            // Load welcome screen
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("view/Accueil.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("view/styles.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur de chargement", "Impossible de charger l'interface: " + e.getMessage());
        }
    }
    
    /**
     * Initialize SQLite database with schema
     */
    private void initializeDatabase() throws SQLException {
        DBConnection db = DBConnection.getInstance();
        db.initializeDatabase();
        
        // Read and execute schema.sql
        try (BufferedReader reader = new BufferedReader(new FileReader("database/schema.sql"));
             Connection conn = db.getConnection();
             Statement stmt = conn.createStatement()) {
            
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sql.append(line).append(" ");
                
                // Execute when we hit a semicolon
                if (line.endsWith(";")) {
                    String query = sql.toString();
                    // Remove trailing semicolon for execution
                    query = query.substring(0, query.length() - 1).trim();
                    if (!query.isEmpty() && !query.startsWith("DROP VIEW IF EXISTS")) {
                        stmt.execute(query);
                    }
                    sql = new StringBuilder();
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading schema file: " + e.getMessage());
        }
    }
    
    /**
     * Navigate to a new scene
     */
    public static void navigateTo(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource(fxmlPath));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(MainApp.class.getResource("view/styles.css").toExternalForm());
            
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur de navigation", "Impossible d'ouvrir " + title);
        }
    }
    
    /**
     * Show information alert
     */
    public static void showInfoAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Show error alert
     */
    public static void showErrorAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Erreur");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Show warning alert
     */
    public static void showWarningAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText("Avertissement");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

