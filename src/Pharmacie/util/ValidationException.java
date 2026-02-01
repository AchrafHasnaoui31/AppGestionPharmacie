package Pharmacie.util;

/**
 * Custom exception for data validation errors
 */
public class ValidationException extends Exception {
    private String fieldName;
    
    public ValidationException(String message) {
        super(message);
        this.fieldName = "general";
    }
    
    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }
    
    public String getFieldName() {
        return fieldName;
    }
}

