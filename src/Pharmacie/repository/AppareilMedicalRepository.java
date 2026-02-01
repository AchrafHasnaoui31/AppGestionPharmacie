package Pharmacie.repository;

import java.sql.*;
import java.util.*;
import Pharmacie.database.DBConnection;
import Pharmacie.model.AppareilMedical;

/**
 * Repository for Medical Devices database operations
 */
public class AppareilMedicalRepository {
    private DBConnection db;
    
    public AppareilMedicalRepository() {
        this.db = DBConnection.getInstance();
    }
    
    /**
     * Add a new medical device
     */
    public void addAppareil(AppareilMedical app) throws SQLException {
        String sql = "INSERT INTO appareils_medical (numserie, nom, marque, prix, " +
                    "date_expiration, quantite_stock, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        db.executePreparedUpdate(sql, app.getNumserie(), app.getNom(), app.getMarque(),
                                app.getPrix(), app.getDateExpiration(), app.getQuantiteStock(),
                                app.getDescription());
    }
    
    /**
     * Delete medical device by ID
     */
    public void deleteAppareil(long id) throws SQLException {
        String sql = "DELETE FROM appareils_medical WHERE id = ?";
        db.executePreparedUpdate(sql, id);
    }
    
    /**
     * Get all medical devices
     */
    public List<AppareilMedical> getAllAppareils() throws SQLException {
        List<AppareilMedical> appareils = new ArrayList<>();
        
        String sql = "SELECT * FROM appareils_medical";
        ResultSet rs = db.executeQuery(sql);
        
        while (rs.next()) {
            AppareilMedical app = new AppareilMedical();
            app.setId(rs.getLong("id"));
            app.setNumserie(rs.getLong("numserie"));
            app.setNom(rs.getString("nom"));
            app.setMarque(rs.getString("marque"));
            app.setPrix(rs.getDouble("prix"));
            app.setDateExpiration(rs.getDate("date_expiration") != null ? 
                                  rs.getDate("date_expiration").toLocalDate() : null);
            app.setQuantiteStock(rs.getInt("quantite_stock"));
            app.setDescription(rs.getString("description"));
            appareils.add(app);
        }
        
        return appareils;
    }
    
    /**
     * Search medical devices by name using Streams
     */
    public List<AppareilMedical> searchByNom(String nom) throws SQLException {
        return getAllAppareils().stream()
                .filter(a -> a.getNom().toLowerCase().contains(nom.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Search by first letters using Streams
     */
    public List<AppareilMedical> searchByFirstLetters(String letters) throws SQLException {
        return getAllAppareils().stream()
                .filter(a -> a.getNom().toLowerCase().startsWith(letters.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Get medical devices expiring soon
     */
    public List<AppareilMedical> findExpiringWithinDays(int days) throws SQLException {
        java.time.LocalDate now = java.time.LocalDate.now();
        java.time.LocalDate limit = now.plusDays(days);
        
        return getAllAppareils().stream()
                .filter(a -> a.getDateExpiration() != null && 
                           !a.getDateExpiration().isAfter(limit))
                .collect(java.util.stream.Collectors.toList());
    }
}

