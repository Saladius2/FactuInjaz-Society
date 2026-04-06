package com.factuinjaz.society.controller;

import com.factuinjaz.society.dto.SocietyRequest;
import com.factuinjaz.society.dto.SocietyResponse;
import com.factuinjaz.society.service.SocietyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/society")
@Tag(name = "Society", description = "Society configuration management")
public class SocietyController {

    private final SocietyService societyService;

    public SocietyController(SocietyService societyService) {
        this.societyService = societyService;
    }

    @GetMapping
    @Operation(summary = "Get society information")
    public ResponseEntity<SocietyResponse> getSociety() {
        return ResponseEntity.ok(societyService.getSociety());
    }

    @PutMapping
    @Operation(summary = "Create or update society information")
    public ResponseEntity<SocietyResponse> createOrUpdateSociety(@Valid @RequestBody SocietyRequest request) {
        return ResponseEntity.ok(societyService.createOrUpdateSociety(request));
    }
}
