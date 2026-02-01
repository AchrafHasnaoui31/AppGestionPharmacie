-- =====================================================
-- DATABASE SCHEMA FOR PHARMACY MANAGEMENT SYSTEM
-- SGBD: SQLite
-- =====================================================

-- =====================================================
-- TABLE: CLIENTS FIDA¨LES
-- =====================================================
CREATE TABLE IF NOT EXISTS clients_fideles (
    cin INTEGER PRIMARY KEY,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    credit REAL DEFAULT 0.0,
    points_fidelite INTEGER DEFAULT 0,
    date_inscription TEXT DEFAULT CURRENT_DATE
);

-- =====================================================
-- TABLE: ETAGERES (Shelves)
-- =====================================================
CREATE TABLE IF NOT EXISTS etageres (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom TEXT,
    capacite_max INTEGER NOT NULL,
    nombre_medicaments INTEGER DEFAULT 0
);

-- =====================================================
-- TABLE: MEDICAMENTS (Parent table for all medications)
-- =====================================================
CREATE TABLE IF NOT EXISTS medicaments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numserie INTEGER UNIQUE NOT NULL,
    code INTEGER,
    nom TEXT NOT NULL,
    type TEXT NOT NULL,
    categorie TEXT, -- CHIMIQUE, HOMEOPATHIQUE
    prix REAL NOT NULL,
    date_expiration TEXT NOT NULL,
    quantite_stock INTEGER DEFAULT 1,
    id_etagere INTEGER,
    FOREIGN KEY (id_etagere) REFERENCES etageres(id)
);

-- Create indexes for medicaments
CREATE INDEX IF NOT EXISTS idx_medicaments_nom ON medicaments(nom);
CREATE INDEX IF NOT EXISTS idx_medicaments_type ON medicaments(type);
CREATE INDEX IF NOT EXISTS idx_medicaments_categorie ON medicaments(categorie);
CREATE INDEX IF NOT EXISTS idx_medicaments_expiration ON medicaments(date_expiration);

-- =====================================================
-- TABLE: MEDICAMENTS CHIMIQUES
-- =====================================================
CREATE TABLE IF NOT EXISTS medicaments_chimiques (
    id_medicament INTEGER PRIMARY KEY,
    constituant_chimique TEXT,
    age_minimum INTEGER DEFAULT 0,
    FOREIGN KEY (id_medicament) REFERENCES medicaments(id) ON DELETE CASCADE
);

-- =====================================================
-- TABLE: MEDICAMENTS HOMEOPATHIQUES
-- =====================================================
CREATE TABLE IF NOT EXISTS medicaments_homeopathiques (
    id_medicament INTEGER PRIMARY KEY,
    plante_source TEXT,
    FOREIGN KEY (id_medicament) REFERENCES medicaments(id) ON DELETE CASCADE
);

-- =====================================================
-- TABLE: APPAREILS MEDICAUX
-- =====================================================
CREATE TABLE IF NOT EXISTS appareils_medical (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numserie INTEGER UNIQUE NOT NULL,
    nom TEXT NOT NULL,
    marque TEXT,
    prix REAL NOT NULL,
    date_expiration TEXT,
    quantite_stock INTEGER DEFAULT 1,
    description TEXT
);

-- Create indexes for appareils_medical
CREATE INDEX IF NOT EXISTS idx_appareils_nom ON appareils_medical(nom);
CREATE INDEX IF NOT EXISTS idx_appareils_marque ON appareils_medical(marque);

-- =====================================================
-- TABLE: ACHATS (Purchases)
-- =====================================================
CREATE TABLE IF NOT EXISTS achats (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_client INTEGER NOT NULL,
    type_produit TEXT, -- MEDICAMENT, APPAREIL
    id_produit INTEGER,
    quantite INTEGER DEFAULT 1,
    prix_unitaire REAL NOT NULL,
    prix_total REAL NOT NULL,
    mode_paiement TEXT, -- ESPECES, CARTE, CREDIT
    nombre_tranches INTEGER DEFAULT 1,
    date_achat TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_client) REFERENCES clients_fideles(cin)
);

-- =====================================================
-- TABLE: PROMOTIONS
-- =====================================================
CREATE TABLE IF NOT EXISTS promotions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type_promotion TEXT, -- REMISE_PERCENTAGE, REMISE_MONTANT
    valeur REAL NOT NULL,
    date_debut TEXT NOT NULL,
    date_fin TEXT NOT NULL,
    description TEXT,
    active INTEGER DEFAULT 1
);

-- =====================================================
-- SAMPLE DATA FOR TESTING
-- =====================================================

-- Sample clients
INSERT OR IGNORE INTO clients_fideles (cin, nom, prenom, credit, points_fidelite) VALUES
(12345678, 'Alaoui', 'Mohammed', 500.00, 150),
(87654321, 'Benali', 'Fatima', 300.00, 80),
(11223344, 'Hassani', 'Youssef', 1000.00, 250);

-- Sample shelves
INSERT OR IGNORE INTO etageres (nom, capacite_max, nombre_medicaments) VALUES
('Etagere A - Analgesiques', 50, 10),
('Etagere B - Antibiotiques', 40, 8),
('Etagere C - Homeopathie', 30, 5);

-- Sample chemical medications
INSERT OR IGNORE INTO medicaments (numserie, code, nom, type, categorie, prix, date_expiration, quantite_stock, id_etagere) VALUES
(1001, 1, 'Doliprane 500mg', 'Comprime', 'CHIMIQUE', 25.00, '2025-06-15', 100, 1),
(1002, 2, 'Ibuprofen 400mg', 'Comprime', 'CHIMIQUE', 30.00, '2025-05-20', 80, 1),
(1003, 3, 'Amoxicilline 1g', 'Gélule', 'CHIMIQUE', 45.00, '2025-04-10', 50, 2);

INSERT OR IGNORE INTO medicaments_chimiques (id_medicament, constituant_chimique, age_minimum) VALUES
(1, 'Paracetamol', 6),
(2, 'Ibuprofene', 12),
(3, 'Amoxicilline', 0);

-- Sample homeopathic medications
INSERT OR IGNORE INTO medicaments (numserie, code, nom, type, categorie, prix, date_expiration, quantite_stock, id_etagere) VALUES
(2001, 4, 'Oscillococcinum', 'Granules', 'HOMEOPATHIQUE', 120.00, '2025-12-01', 30, 3),
(2002, 5, 'Coryzalia', 'Comprime', 'HOMEOPATHIQUE', 85.00, '2025-11-15', 25, 3);

INSERT OR IGNORE INTO medicaments_homeopathiques (id_medicament, plante_source) VALUES
(4, 'Canard de Barbarie'),
(5, 'Mélange de plantes');

-- Sample medical devices
INSERT OR IGNORE INTO appareils_medical (numserie, nom, marque, prix, date_expiration, quantite_stock, description) VALUES
(3001, 'Tensiometre Electronique', 'Omron', 250.00, '2027-01-01', 15, 'Tensiomètre automatique avec écran LCD'),
(3002, 'Thermometre Infrarouge', 'Braun', 180.00, '2026-06-01', 20, 'Thermomètre frontal sans contact'),
(3003, 'Glucometre', 'Accu-Chek', 150.00, '2025-08-01', 10, 'Mesure du taux de glycémie');

-- =====================================================
-- VIEWS FOR QUERIES
-- =====================================================

-- Drop views if they exist (SQLite doesn't support CREATE OR REPLACE VIEW)
DROP VIEW IF EXISTS medicaments_expirant;
DROP VIEW IF EXISTS historique_achats;

-- View for expiring medications (within 1 month)
CREATE VIEW IF NOT EXISTS medicaments_expirant AS
SELECT nom, type, categorie, prix, date_expiration,
       prix * 0.7 AS prix_apres_remise
FROM medicaments
WHERE date_expiration BETWEEN date('now') AND date('now', '+1 month');

-- View for client purchase history
CREATE VIEW IF NOT EXISTS historique_achats AS
SELECT c.cin, c.nom, c.prenom, a.date_achat, a.type_produit, 
       a.prix_total, a.mode_paiement
FROM clients_fideles c
JOIN achats a ON c.cin = a.id_client;

