package Pharmacie.model;

/**
 * Interface for all sellable items
 */
public interface Vendable {
    /**
     * Get the price after applicable discounts/facilities
     * @return discounted price or payment tranche amount
     */
    double getTranche();
    
    /**
     * Get the original price
     * @return original price
     */
    double getPrix();
}

