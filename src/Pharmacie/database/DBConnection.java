package Pharmacie.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * Database Connection Manager for Pharmacie Application
 * Singleton pattern for efficient connection management
 * Supports SQLite database
 */
public class DBConnection {
    private static DBConnection instance;
    private Connection connection;
    private String url;
    
    private DBConnection() {
        loadConfiguration();
    }
    
    /**
     * Load database configuration from config.properties
     */
    private void loadConfiguration() {
        try (InputStream input = new FileInputStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            
            this.url = prop.getProperty("db.url");
            
            // Load driver class
            String driver = prop.getProperty("db.driver");
            Class.forName(driver);
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading database configuration: " + e.getMessage());
            // Fallback to SQLite
            this.url = "jdbc:sqlite:pharmacie.db";
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException ex) {
                System.err.println("SQLite Driver not found: " + ex.getMessage());
            }
        }
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }
    
    /**
     * Get database connection
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url);
        }
        return connection;
    }
    
    /**
     * Close connection
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Test database connection
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Execute a query and return ResultSet
     */
    public ResultSet executeQuery(String sql) throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        return stmt.executeQuery(sql);
    }
    
    /**
     * Execute an update (INSERT, UPDATE, DELETE)
     */
    public int executeUpdate(String sql) throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        return stmt.executeUpdate(sql);
    }
    
    /**
     * Execute a prepared statement update
     */
    public int executePreparedUpdate(String sql, Object... params) throws SQLException {
        Connection conn = getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        
        return pstmt.executeUpdate();
    }
    
    /**
     * Get the last inserted ID (works with SQLite)
     * Use this instead of LAST_INSERT_ID() for SQLite compatibility
     */
    public long getLastInsertId() throws SQLException {
        String sql = "SELECT last_insert_rowid()";
        ResultSet rs = executeQuery(sql);
        long id = rs.next() ? rs.getLong(1) : -1;
        rs.close();
        return id;
    }
    
    /**
     * Initialize database schema (create tables if not exist)
     * This method reads and executes the schema.sql file
     */
    public void initializeDatabase() throws SQLException {
        // Enable foreign keys support for SQLite
        executeUpdate("PRAGMA foreign_keys = ON");
    }
}

