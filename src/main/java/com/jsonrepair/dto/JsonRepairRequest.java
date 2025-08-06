package com.jsonrepair.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * Request DTO for JSON repair operations
 */
@Data
public class JsonRepairRequest {
    
    @NotBlank(message = "JSON text cannot be empty")
    private String jsonText;
    
    private boolean validate = true; // whether to validate the repaired JSON
} 