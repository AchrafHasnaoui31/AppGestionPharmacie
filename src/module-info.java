module GestionPharmacie {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    
    exports Pharmacie.model;
    exports Pharmacie.database;
    exports Pharmacie.repository;
    exports Pharmacie.service;
    exports Pharmacie.controller;
    exports Pharmacie.view;
    exports Pharmacie.util;
    
    opens Pharmacie.controller to javafx.fxml;
    opens Pharmacie.view to javafx.fxml;
}
