package com.jsonrepair.dto;

import lombok.*;

/**
 * Response DTO for JSON repair operations
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JsonRepairResponse {
    
    private String originalJson;
    private String repairedJson;
    private boolean isValid;
    private String error;
    private int errorPosition = -1;
    private long processingTimeMs;
} 