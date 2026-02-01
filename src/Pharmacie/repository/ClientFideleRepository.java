package Pharmacie.repository;

import java.sql.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.Collectors;
import Pharmacie.database.DBConnection;
import Pharmacie.model.ClientFidele;

/**
 * Repository for Client Fidele database operations
 */
public class ClientFideleRepository {
    private DBConnection db;
    
    public ClientFideleRepository() {
        this.db = DBConnection.getInstance();
    }
    
    // ==================== CRUD OPERATIONS ====================
    
    /**
     * Add a new loyal client
     */
    public void addClient(ClientFidele client) throws SQLException {
        String sql = "INSERT INTO clients_fideles (cin, nom, prenom, credit, points_fidelite) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        db.executePreparedUpdate(sql, client.getCin(), client.getNom(), client.getPrenom(),
                                client.getCredit(), client.getPointsFidelite());
    }
    
    /**
     * Update client information
     */
    public void updateClient(ClientFidele client) throws SQLException {
        String sql = "UPDATE clients_fideles SET nom = ?, prenom = ?, credit = ?, points_fidelite = ? " +
                    "WHERE cin = ?";
        
        db.executePreparedUpdate(sql, client.getNom(), client.getPrenom(), client.getCredit(),
                                client.getPointsFidelite(), client.getCin());
    }
    
    /**
     * Delete client by CIN
     */
    public void deleteClient(long cin) throws SQLException {
        String sql = "DELETE FROM clients_fideles WHERE cin = ?";
        db.executePreparedUpdate(sql, cin);
    }
    
    // ==================== SEARCH OPERATIONS ====================
    
    /**
     * Get all clients as a list
     */
    public List<ClientFidele> getAllClients() throws SQLException {
        List<ClientFidele> clients = new ArrayList<>();
        
        String sql = "SELECT * FROM clients_fideles";
        ResultSet rs = db.executeQuery(sql);
        
        while (rs.next()) {
            ClientFidele client = new ClientFidele();
            client.setCin(rs.getLong("cin"));
            client.setNom(rs.getString("nom"));
            client.setPrenom(rs.getString("prenom"));
            client.setCredit(rs.getDouble("credit"));
            client.setPointsFidelite(rs.getInt("points_fidelite"));
            client.setDateInscription(rs.getString("date_inscription"));
            clients.add(client);
        }
        
        return clients;
    }
    
    /**
     * Get all clients as a stream
     */
    public Stream<ClientFidele> getAllClientsStream() throws SQLException {
        return getAllClients().stream();
    }
    
    /**
     * Search client by CIN
     */
    public ClientFidele getClientByCin(long cin) throws SQLException {
        return getAllClientsStream()
                .filter(c -> c.getCin() == cin)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Search client by name (partial match) using Streams
     */
    public List<ClientFidele> searchByNom(String nom) throws SQLException {
        return getAllClientsStream()
                .filter(c -> c.getNom().toLowerCase().contains(nom.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search client by first letters of name using Streams
     */
    public List<ClientFidele> searchByFirstLetters(String letters) throws SQLException {
        return getAllClientsStream()
                .filter(c -> c.getNom().toLowerCase().startsWith(letters.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search client by surname (prenom) using Streams
     */
    public List<ClientFidele> searchByPrenom(String prenom) throws SQLException {
        return getAllClientsStream()
                .filter(c -> c.getPrenom().toLowerCase().contains(prenom.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Find clients with credit above threshold using Streams
     */
    public List<ClientFidele> findClientsWithCreditAbove(double amount) throws SQLException {
        return getAllClientsStream()
                .filter(c -> c.getCredit() > amount)
                .collect(Collectors.toList());
    }
    
    /**
     * Find clients by minimum loyalty points using Streams
     */
    public List<ClientFidele> findClientsWithMinPoints(int points) throws SQLException {
        return getAllClientsStream()
                .filter(c -> c.getPointsFidelite() >= points)
                .collect(Collectors.toList());
    }
    
    // ==================== CREDIT OPERATIONS ====================
    
    /**
     * Update client credit
     */
    public void updateCredit(long cin, double newCredit) throws SQLException {
        String sql = "UPDATE clients_fideles SET credit = ? WHERE cin = ?";
        db.executePreparedUpdate(sql, newCredit, cin);
    }
    
    /**
     * Add credit to client account
     */
    public void addCredit(long cin, double amount) throws SQLException {
        String sql = "UPDATE clients_fideles SET credit = credit + ? WHERE cin = ?";
        db.executePreparedUpdate(sql, amount, cin);
    }
    
    /**
     * Use client credit (decrease)
     */
    public boolean useCredit(long cin, double amount) throws SQLException {
        ClientFidele client = getClientByCin(cin);
        if (client != null && client.getCredit() >= amount) {
            String sql = "UPDATE clients_fideles SET credit = credit - ? WHERE cin = ?";
            db.executePreparedUpdate(sql, amount, cin);
            return true;
        }
        return false;
    }
    
    /**
     * Add loyalty points to client
     */
    public void addPoints(long cin, int points) throws SQLException {
        String sql = "UPDATE clients_fideles SET points_fidelite = points_fidelite + ? WHERE cin = ?";
        db.executePreparedUpdate(sql, points, cin);
    }
}

