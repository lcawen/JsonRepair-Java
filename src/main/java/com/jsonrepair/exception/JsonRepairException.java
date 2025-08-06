package com.jsonrepair.exception;

/**
 * Exception thrown when JSON repair fails
 * 
 * This exception is thrown when the JSON repair process encounters an issue
 * that cannot be automatically fixed.
 */
public class JsonRepairException extends RuntimeException {
    
    private final int position;
    
    /**
     * Constructs a new JsonRepairException with the specified message and position
     * 
     * @param message the error message
     * @param position the position in the JSON string where the error occurred
     */
    public JsonRepairException(String message, int position) {
        super(message + " at position " + position);
        this.position = position;
    }
    
    /**
     * Constructs a new JsonRepairException with the specified message, position, and cause
     * 
     * @param message the error message
     * @param position the position in the JSON string where the error occurred
     * @param cause the cause of the exception
     */
    public JsonRepairException(String message, int position, Throwable cause) {
        super(message + " at position " + position, cause);
        this.position = position;
    }
    
    /**
     * Gets the position in the JSON string where the error occurred
     * 
     * @return the position
     */
    public int getPosition() {
        return position;
    }
} 