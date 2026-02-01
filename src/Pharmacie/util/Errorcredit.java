package Pharmacie.util;

/**
 * Custom exception for credit-related errors
 */
public class Errorcredit extends Exception {
    public Errorcredit(String message) {
        super(message);
    }
    
    public Errorcredit(String message, Throwable cause) {
        super(message, cause);
    }
}

