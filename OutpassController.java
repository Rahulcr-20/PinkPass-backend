package com.hostelease.controller;

import com.hostelease.dto.ApprovalDecisionDto;
import com.hostelease.dto.CreateOutpassDto;
import com.hostelease.dto.DepartureTimeDto;
import com.hostelease.dto.OtpVerificationDto;
import com.hostelease.model.Outpass;
import com.hostelease.model.OutpassStatus;
import com.hostelease.service.OutpassService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outpasses")
@CrossOrigin(origins = "*")
public class OutpassController {

    private final OutpassService outpassService;

    public OutpassController(OutpassService outpassService) {
        this.outpassService = outpassService;
    }

    @GetMapping
    public ResponseEntity<List<Outpass>> getAllOutpasses(
            @RequestParam(required = false) String regNo,
            @RequestParam(required = false) String status) {

        if (regNo != null && !regNo.isBlank()) {
            return ResponseEntity.ok(outpassService.getOutpassesByRegNo(regNo));
        }

        if (status != null && !status.isBlank()) {
            OutpassStatus opStatus = OutpassStatus.fromCode(status);
            if (opStatus != null) {
                return ResponseEntity.ok(outpassService.getOutpassesByStatus(opStatus));
            }
        }

        return ResponseEntity.ok(outpassService.getAllOutpasses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOutpassById(@PathVariable String id) {
        return outpassService.getOutpassById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> applyOutpass(@Valid @RequestBody CreateOutpassDto dto) {
        try {
            Outpass created = outpassService.applyOutpass(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @PostMapping("/{id}/departure-time")
    public ResponseEntity<?> submitDepartureTime(@PathVariable String id, @Valid @RequestBody DepartureTimeDto timeDto) {
        try {
            Outpass updated = outpassService.submitDepartureTime(id, timeDto);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @PostMapping("/{id}/decision")
    public ResponseEntity<?> makeDecision(@PathVariable String id, @Valid @RequestBody ApprovalDecisionDto decisionDto) {
        try {
            Outpass updated = outpassService.handleDecision(id, decisionDto);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @PostMapping("/{id}/verify-otp")
    public ResponseEntity<?> verifyOtp(@PathVariable String id, @Valid @RequestBody OtpVerificationDto otpDto) {
        try {
            Outpass updated = outpassService.verifyParentOtp(id, otpDto.getOtp());
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelOutpass(@PathVariable String id) {
        try {
            outpassService.cancelOutpass(id);
            Map<String, String> res = new HashMap<>();
            res.put("message", "Outpass cancelled or deleted successfully.");
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }
}
