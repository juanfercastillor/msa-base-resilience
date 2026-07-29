package com.resilience.controller;

import com.resilience.model.PatternRequest;
import com.resilience.model.PatternResponse;
import com.resilience.service.ResilienceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resilience")
public class ResilienceController {

    private final ResilienceService resilienceService;

    public ResilienceController(ResilienceService resilienceService) {
        this.resilienceService = resilienceService;
    }

    @PostMapping("/execute")
    public ResponseEntity<PatternResponse> executePattern(@RequestBody PatternRequest request) {
        return ResponseEntity.ok(resilienceService.executePattern(request));
    }
}
