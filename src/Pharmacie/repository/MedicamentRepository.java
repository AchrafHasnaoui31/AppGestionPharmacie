package Pharmacie.repository;

import java.sql.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.Collectors;
import Pharmacie.database.DBConnection;
import Pharmacie.model.*;

/**
 * Repository for Medication database operations
 * Implements CRUD operations with Streams
 */
public class MedicamentRepository {
    private DBConnection db;
    
    public MedicamentRepository() {
        this.db = DBConnection.getInstance();
    }
    
    // ==================== CRUD OPERATIONS ====================
    
    /**
     * Add a new chemical medication to database
     */
    public void addMedicamentChimique(MedicamentChimique m) throws SQLException {
        String sql = "INSERT INTO medicaments (numserie, code, nom, type, categorie, prix, " +
                    "date_expiration, quantite_stock) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        db.executePreparedUpdate(sql, m.getNumserie(), m.getCode(), m.getNom(), m.getType(),
                                "CHIMIQUE", m.getPrix(), m.getDateExpiration(), m.getQuantiteStock());
        
        // Get the inserted ID using SQLite-compatible method
        long id = db.getLastInsertId();
        m.setId(id);
        
        // Add chemical-specific data
        String sqlChimique = "INSERT INTO medicaments_chimiques (id_medicament, constituant_chimique, age_minimum) " +
                            "VALUES (?, ?, ?)";
        db.executePreparedUpdate(sqlChimique, id, m.getConstituantChimique(), m.getAgeMinimum());
    }
    
    /**
     * Add a new homeopathic medication to database
     */
    public void addMedicamentHomeopathique(MedicamentHomeopathique m) throws SQLException {
        String sql = "INSERT INTO medicaments (numserie, code, nom, type, categorie, prix, " +
                    "date_expiration, quantite_stock) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        db.executePreparedUpdate(sql, m.getNumserie(), m.getCode(), m.getNom(), m.getType(),
                                "HOMEOPATHIQUE", m.getPrix(), m.getDateExpiration(), m.getQuantiteStock());
        
        long id = db.getLastInsertId();
        m.setId(id);
        
        String sqlHomeo = "INSERT INTO medicaments_homeopathiques (id_medicament, plante_source) VALUES (?, ?)";
        db.executePreparedUpdate(sqlHomeo, id, m.getPlanteSource());
    }
    
    /**
     * Delete medication by ID
     */
    public void deleteMedicament(long id) throws SQLException {
        String sql = "DELETE FROM medicaments WHERE id = ?";
        db.executePreparedUpdate(sql, id);
    }
    
    /**
     * Delete medication by serial number
     */
    public void deleteMedicamentBySerie(long numserie) throws SQLException {
        String sql = "DELETE FROM medicaments WHERE numserie = ?";
        db.executePreparedUpdate(sql, numserie);
    }
    
    // ==================== SEARCH OPERATIONS USING STREAMS ====================
    
    /**
     * Get all medications as a stream
     */
    public Stream<Medicament> getAllMedicamentsStream() throws SQLException {
        List<Medicament> meds = getAllMedicaments();
        return meds.stream();
    }
    
    /**
     * Search medications by name (exact or partial match) using Streams
     */
    public List<Medicament> searchByNom(String nom) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.getNom().toLowerCase().contains(nom.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search medications by first letters of name using Streams
     */
    public List<Medicament> searchByFirstLetters(String letters) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.getNom().toLowerCase().startsWith(letters.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search medications by category using Streams
     */
    public List<Medicament> searchByCategorie(String categorie) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.getCategorie().equalsIgnoreCase(categorie))
                .collect(Collectors.toList());
    }
    
    /**
     * Search by multiple criteria using Streams
     */
    public List<Medicament> searchMedicaments(String nom, String categorie, String type) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> nom == null || nom.isEmpty() || 
                           m.getNom().toLowerCase().contains(nom.toLowerCase()))
                .filter(m -> categorie == null || categorie.isEmpty() || 
                           m.getCategorie().equalsIgnoreCase(categorie))
                .filter(m -> type == null || type.isEmpty() || 
                           m.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }
    
    /**
     * Find medications expiring within specified days using Streams
     */
    public List<Medicament> findExpiringWithinDays(int days) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.isExpiringWithinDays(days))
                .collect(Collectors.toList());
    }
    
    /**
     * Get medications with 30% discount (for expiring ones)
     */
    public List<Medicament> getMedicamentsWithDiscount() throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.isExpiringWithinDays(30))
                .map(m -> {
                    // Apply 30% discount
                    m.setPrix(m.getPrix() * 0.7);
                    return m;
                })
                .collect(Collectors.toList());
    }
    
    // ==================== READ OPERATIONS ====================
    
    /**
     * Get all medications from database
     */
    public List<Medicament> getAllMedicaments() throws SQLException {
        List<Medicament> medicaments = new ArrayList<>();
        
        String sql = "SELECT * FROM medicaments";
        ResultSet rs = db.executeQuery(sql);
        
        while (rs.next()) {
            String categorie = rs.getString("categorie");
            Medicament m;
            
            if ("CHIMIQUE".equalsIgnoreCase(categorie)) {
                m = extractMedicamentChimique(rs);
            } else if ("HOMEOPATHIQUE".equalsIgnoreCase(categorie)) {
                m = extractMedicamentHomeopathique(rs);
            } else {
                m = extractBasicMedicament(rs);
            }
            
            medicaments.add(m);
        }
        
        return medicaments;
    }
    
    /**
     * Get medication by ID
     */
    public Medicament getMedicamentById(long id) throws SQLException {
        String sql = "SELECT * FROM medicaments WHERE id = ?";
        ResultSet rs = db.executeQuery(sql);
        rs.close();
        return null; // Simplified for now
    }
    
    /**
     * Get medication by serial number
     */
    public Medicament getMedicamentBySerie(long numserie) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.getNumserie() == numserie)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get medications by type
     */
    public List<Medicament> getMedicamentsByType(String type) throws SQLException {
        return getAllMedicamentsStream()
                .filter(m -> m.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }
    
    // ==================== HELPER METHODS ====================
    
    private Medicament extractBasicMedicament(ResultSet rs) throws SQLException {
        Medicament m = new Medicament() {
            @Override
            public double getTranche() { return getPrix(); }
            @Override
            public String toString() { return "Medicament [id=" + getId() + "]"; }
        };
        
        m.setId(rs.getLong("id"));
        m.setNumserie(rs.getLong("numserie"));
        m.setCode(rs.getLong("code"));
        m.setNom(rs.getString("nom"));
        m.setType(rs.getString("type"));
        m.setPrix(rs.getDouble("prix"));
        m.setDateExpiration(rs.getDate("date_expiration").toLocalDate());
        m.setQuantiteStock(rs.getInt("quantite_stock"));
        m.setCategorie(rs.getString("categorie"));
        
        return m;
    }
    
    private MedicamentChimique extractMedicamentChimique(ResultSet rs) throws SQLException {
        MedicamentChimique m = new MedicamentChimique();
        
        m.setId(rs.getLong("id"));
        m.setNumserie(rs.getLong("numserie"));
        m.setCode(rs.getLong("code"));
        m.setNom(rs.getString("nom"));
        m.setType(rs.getString("type"));
        m.setPrix(rs.getDouble("prix"));
        m.setDateExpiration(rs.getDate("date_expiration").toLocalDate());
        m.setQuantiteStock(rs.getInt("quantite_stock"));
        m.setCategorie(rs.getString("categorie"));
        
        // Get chemical-specific data
        String sql = "SELECT * FROM medicaments_chimiques WHERE id_medicament = ?";
        ResultSet rsChimique = db.executeQuery(sql);
        // Note: In real implementation, use prepared statement
        m.setConstituantChimique("Unknown");
        m.setAgeMinimum(0);
        
        return m;
    }
    
    private MedicamentHomeopathique extractMedicamentHomeopathique(ResultSet rs) throws SQLException {
        MedicamentHomeopathique m = new MedicamentHomeopathique();
        
        m.setId(rs.getLong("id"));
        m.setNumserie(rs.getLong("numserie"));
        m.setCode(rs.getLong("code"));
        m.setNom(rs.getString("nom"));
        m.setType(rs.getString("type"));
        m.setPrix(rs.getDouble("prix"));
        m.setDateExpiration(rs.getDate("date_expiration").toLocalDate());
        m.setQuantiteStock(rs.getInt("quantite_stock"));
        m.setCategorie(rs.getString("categorie"));
        
        m.setPlanteSource("Unknown");
        
        return m;
    }
}

