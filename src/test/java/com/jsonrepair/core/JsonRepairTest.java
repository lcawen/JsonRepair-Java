package com.jsonrepair.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.jsonrepair.exception.JsonRepairException;

/**
 * Test class for JsonRepair core functionality
 */
class JsonRepairTest {
    
    @Test
    @DisplayName("Should repair missing quotes around keys")
    void testRepairMissingQuotes() {
        String input = "{name: 'John', age: 30}";
        String expected = "{\"name\": \"John\", \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair single quotes to double quotes")
    void testRepairSingleQuotes() {
        String input = "{'name': 'John', 'age': 30}";
        String expected = "{\"name\": \"John\", \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair missing commas")
    void testRepairMissingCommas() {
        String input = "{\"name\": \"John\" \"age\": 30}";
        String expected = "{\"name\": \"John\", \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair missing closing brackets")
    void testRepairMissingClosingBrackets() {
        String input = "{\"name\": \"John\", \"age\": 30";
        String expected = "{\"name\": \"John\", \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair Python constants")
    void testRepairPythonConstants() {
        String input = "{'name': 'John', 'active': True, 'value': None}";
        String expected = "{\"name\": \"John\", \"active\": true, \"value\": null}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair trailing commas")
    void testRepairTrailingCommas() {
        String input = "{\"name\": \"John\", \"age\": 30,}";
        String expected = "{\"name\": \"John\", \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair comments")
    void testRepairComments() {
        String input = "{\"name\": \"John\" /* comment */, \"age\": 30}";
        String expected = "{\"name\": \"John\" , \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair line comments")
    void testRepairLineComments() {
        String input = "{\"name\": \"John\", // comment\n \"age\": 30}";
        String expected = "{\"name\": \"John\", \"age\": 30}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair arrays")
    void testRepairArrays() {
        String input = "[1, 2, 3, 4]";
        String expected = "[1, 2, 3, 4]";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair arrays with missing commas")
    void testRepairArraysMissingCommas() {
        String input = "[1 2 3 4]";
        String expected = "[1, 2, 3, 4]";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair concatenated strings")
    void testRepairConcatenatedStrings() {
        String input = "\"hello\" + \"world\"";
        String expected = "\"helloworld\"";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair MongoDB function calls")
    void testRepairMongoDBFunctions() {
        String input = "NumberLong(2)";
        String expected = "2";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair JSONP function calls")
    void testRepairJSONP() {
        String input = "callback({\"name\": \"John\"});";
        String expected = "{\"name\": \"John\"}";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should repair newline delimited JSON")
    void testRepairNewlineDelimitedJSON() {
        String input = "{\"id\": 1, \"name\": \"John\"}\n{\"id\": 2, \"name\": \"Sarah\"}";
        String expected = "[\n{\"id\": 1, \"name\": \"John\"},\n{\"id\": 2, \"name\": \"Sarah\"}\n]";
        
        String result = JsonRepair.jsonrepair(input);
        System.out.println(String.format("%s --> %s", input, result));
        assertEquals(expected, result);
        assertTrue(JsonRepair.isValidJson(result));
    }
    
    @Test
    @DisplayName("Should handle null input")
    void testNullInput() {
        assertThrows(JsonRepairException.class, () -> {
            JsonRepair.jsonrepair(null);
        });
    }
    
    @Test
    @DisplayName("Should handle empty string")
    void testEmptyString() {
        assertThrows(JsonRepairException.class, () -> {
            JsonRepair.jsonrepair("");
        });
    }
    
    @Test
    @DisplayName("Should validate valid JSON")
    void testValidJson() throws JsonProcessingException {
        String validJson = "\n```json\n\n\n{\n\n\n\"name\": \"John\", \"age\": 30}```\n\n\n";
        System.out.println("Valid JSON: " + new ObjectMapper().writeValueAsString(validJson.trim()));
        assertTrue(JsonRepair.isValidJson(validJson.trim()));
    }
    
    @Test
    @DisplayName("Should detect invalid JSON")
    void testInvalidJson() {
        String invalidJson = "{\"name\": \"John\", \"age\": 30"; // missing closing brace
        assertFalse(JsonRepair.isValidJson(invalidJson));
    }
} 