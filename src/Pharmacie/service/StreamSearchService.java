package Pharmacie.service;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
import Pharmacie.model.*;

/**
 * Dedicated service for Stream-based search operations
 * Demonstrates the use of Streams as required by the project
 */
public class StreamSearchService {
    
    /**
     * Advanced medication search with multiple criteria using Streams
     */
    public List<Medicament> advancedSearch(
            List<Medicament> medications,
            String nom,
            String categorie,
            String type,
            Double prixMin,
            Double prixMax) {
        
        return medications.stream()
                .filter(m -> nom == null || nom.isEmpty() || 
                           m.getNom().toLowerCase().contains(nom.toLowerCase()))
                .filter(m -> categorie == null || categorie.isEmpty() || 
                           m.getCategorie().equalsIgnoreCase(categorie))
                .filter(m -> type == null || type.isEmpty() || 
                           m.getType().equalsIgnoreCase(type))
                .filter(m -> prixMin == null || m.getPrix() >= prixMin)
                .filter(m -> prixMax == null || m.getPrix() <= prixMax)
                .collect(Collectors.toList());
    }
    
    /**
     * Search by name starting with letters using Streams
     */
    public List<Medicament> searchByNameStartingWith(
            List<Medicament> medications, 
            String prefix) {
        
        return medications.stream()
                .filter(m -> m.getNom().toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search by name containing substring using Streams
     */
    public List<Medicament> searchByNameContaining(
            List<Medicament> medications, 
            String substring) {
        
        return medications.stream()
                .filter(m -> m.getNom().toLowerCase().contains(substring.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Filter by category using Streams
     */
    public List<Medicament> filterByCategory(
            List<Medicament> medications, 
            String category) {
        
        return medications.stream()
                .filter(m -> m.getCategorie().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }
    
    /**
     * Sort medications by price using Streams
     */
    public List<Medicament> sortByPrice(List<Medicament> medications) {
        return medications.stream()
                .sorted((m1, m2) -> Double.compare(m1.getPrix(), m2.getPrix()))
                .collect(Collectors.toList());
    }
    
    /**
     * Sort medications by name using Streams
     */
    public List<Medicament> sortByName(List<Medicament> medications) {
        return medications.stream()
                .sorted((m1, m2) -> m1.getNom().compareTo(m2.getNom()))
                .collect(Collectors.toList());
    }
    
    /**
     * Filter expiring within X days using Streams
     */
    public List<Medicament> filterExpiringWithinDays(
            List<Medicament> medications, 
            int days) {
        
        return medications.stream()
                .filter(m -> m.isExpiringWithinDays(days))
                .collect(Collectors.toList());
    }
    
    /**
     * Apply 30% discount to expiring medications using Streams
     */
    public List<Medicament> applyDiscountToExpiring(
            List<Medicament> medications, 
            int daysUntilExpiry) {
        
        return medications.stream()
                .filter(m -> m.isExpiringWithinDays(daysUntilExpiry))
                .map(m -> {
                    m.setPrix(m.getPrix() * 0.7);
                    return m;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get unique categories using Streams
     */
    public List<String> getUniqueCategories(List<Medicament> medications) {
        return medications.stream()
                .map(Medicament::getCategorie)
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * Get medication statistics using Streams
     */
    public MedicationStats getStatistics(List<Medicament> medications) {
        return new MedicationStats(
                medications.stream().count(),
                medications.stream().mapToDouble(Medicament::getPrix).min().orElse(0),
                medications.stream().mapToDouble(Medicament::getPrix).max().orElse(0),
                medications.stream().mapToDouble(Medicament::getPrix).average().orElse(0)
        );
    }
    
    /**
     * Statistics record
     */
    public record MedicationStats(
            long totalCount,
            double minPrice,
            double maxPrice,
            double avgPrice
    ) {}
}

