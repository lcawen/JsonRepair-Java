package com.jsonrepair.controller;

import com.jsonrepair.core.JsonRepair;
import com.jsonrepair.dto.JsonRepairRequest;
import com.jsonrepair.dto.JsonRepairResponse;
import com.jsonrepair.exception.JsonRepairException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.awt.*;

/**
 * REST API controller for JSON repair operations
 *
 * Provides HTTP endpoints for repairing invalid JSON documents
 */
@RestController
@RequestMapping("/api/v1/jsonrepair")
@Slf4j
public class JsonRepairController {

    /**
     * Repair invalid JSON text
     *
     * @param request the JSON repair request
     * @return the repair response
     */
    @PostMapping("/repair")
    public Mono<JsonRepairResponse> repairJson(@Valid @RequestBody JsonRepairRequest request) {
        return Mono.fromCallable(()->{
            long startTime = System.currentTimeMillis();

            try {
                log.info("Processing JSON repair request");

                // Repair the JSON
                String repairedJson = JsonRepair.jsonrepair(request.getJsonText());

                // Validate if requested
                boolean isValid = true;
                if (request.isValidate()) {
                    isValid = JsonRepair.isValidJson(repairedJson);
                }

                long processingTime = System.currentTimeMillis() - startTime;

                JsonRepairResponse response = new JsonRepairResponse();
                response.setOriginalJson(request.getJsonText());
                response.setRepairedJson(repairedJson);
                response.setValid(isValid);
                response.setProcessingTimeMs(processingTime);

                log.info("JSON repair completed successfully in {}ms", processingTime);
                return response;

            } catch (JsonRepairException e) {
                long processingTime = System.currentTimeMillis() - startTime;

                JsonRepairResponse response = new JsonRepairResponse();
                response.setOriginalJson(request.getJsonText());
                response.setValid(false);
                response.setError(e.getMessage());
                response.setErrorPosition(e.getPosition());
                response.setProcessingTimeMs(processingTime);

                log.warn("JSON repair failed: {}", e.getMessage());
                return response;

            } catch (Exception e) {
                long processingTime = System.currentTimeMillis() - startTime;

                JsonRepairResponse response = new JsonRepairResponse();
                response.setOriginalJson(request.getJsonText());
                response.setValid(false);
                response.setError("Internal server error: " + e.getMessage());
                response.setProcessingTimeMs(processingTime);

                log.error("Unexpected error during JSON repair", e);
                return response;
            }
        });

    }

    /**
     * Simple repair endpoint that accepts JSON text directly
     *
     * @param jsonText the JSON text to repair
     * @return the repaired JSON
     */
    @PostMapping("/repair/simple")
    public Mono<String> repairJsonSimple(@RequestBody String jsonText) {
        return Mono.fromCallable(()->{
            return JsonRepair.jsonrepair(jsonText);
        });
    }

    /**
     * Validate JSON text
     *
     * @param jsonText the JSON text to validate
     * @return validation result
     */
    @PostMapping("/validate")
    public Mono<Boolean> validateJson(@RequestBody String jsonText) {
        return Mono.fromCallable(()->{
            return JsonRepair.isValidJson(jsonText);
        });
    }

    /**
     * Health check endpoint
     *
     * @return health status
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("healthy");
    }
}