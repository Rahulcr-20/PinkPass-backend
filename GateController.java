package com.hostelease.controller;

import com.hostelease.dto.GateScanDto;
import com.hostelease.model.GateLog;
import com.hostelease.service.GateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gate")
@CrossOrigin(origins = "*")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    @GetMapping("/logs")
    public ResponseEntity<List<GateLog>> getGateLogs() {
        return ResponseEntity.ok(gateService.getRecentLogs());
    }

    @PostMapping("/scan")
    public ResponseEntity<?> processScan(@Valid @RequestBody GateScanDto scanDto) {
        try {
            GateLog log = gateService.processGateScan(scanDto);
            return ResponseEntity.ok(log);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }
}
