package com.example.backend.controller;

import com.example.backend.entity.JsonData;
import com.example.backend.repository.JsonDataRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/json")
@CrossOrigin(origins = "*")
public class JsonDataController {

    private final JsonDataRepository repository;
    private final ObjectMapper objectMapper;

    public JsonDataController(JsonDataRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Create a new JSON record with auto-generated ID
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody JsonNode json) {
        String id = UUID.randomUUID().toString();
        String jsonString = json.toString();
        
        repository.save(new JsonData(id, jsonString));
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("data", json);
        response.put("message", "Created successfully");
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Create or update a JSON record with a specific ID
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> createOrUpdate(
            @PathVariable String id,
            @RequestBody JsonNode json) {
        
        boolean exists = repository.existsById(id);
        repository.save(new JsonData(id, json.toString()));
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("data", json);
        response.put("message", exists ? "Updated successfully" : "Created successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get a JSON record by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable String id) {
        Optional<JsonData> optionalData = repository.findById(id);
        
        if (optionalData.isEmpty()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not found");
            error.put("id", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("data", parseJson(optionalData.get().getData()));
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get all JSON records
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        List<JsonData> allData = repository.findAll();
        List<Map<String, Object>> items = new ArrayList<>();
        
        for (JsonData jsonData : allData) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", jsonData.getId());
            item.put("data", parseJson(jsonData.getData()));
            items.add(item);
        }
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("count", items.size());
        response.put("items", items);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Partially update a JSON record (merge with existing)
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> partialUpdate(
            @PathVariable String id,
            @RequestBody JsonNode json) {
        
        if (!repository.existsById(id)) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not found");
            error.put("id", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        
        repository.save(new JsonData(id, json.toString()));
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("data", json);
        response.put("message", "Updated successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a JSON record by ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String id) {
        if (!repository.existsById(id)) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not found");
            error.put("id", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        
        repository.deleteById(id);
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("message", "Deleted successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Delete all JSON records
     */
    @DeleteMapping
    public ResponseEntity<Map<String, Object>> deleteAll() {
        long count = repository.count();
        repository.deleteAll();
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("deletedCount", count);
        response.put("message", "All records deleted");
        
        return ResponseEntity.ok(response);
    }

    private JsonNode parseJson(String jsonString) {
        try {
            return objectMapper.readTree(jsonString);
        } catch (JsonProcessingException e) {
            return objectMapper.nullNode();
        }
    }
}
