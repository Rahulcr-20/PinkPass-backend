package com.hostelease.service;

import com.hostelease.dto.GateScanDto;
import com.hostelease.model.GateLog;
import com.hostelease.model.Outpass;
import com.hostelease.model.OutpassStatus;
import com.hostelease.repository.GateLogRepository;
import com.hostelease.repository.OutpassRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class GateService {

    private final GateLogRepository gateLogRepository;
    private final OutpassRepository outpassRepository;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public GateService(GateLogRepository gateLogRepository, OutpassRepository outpassRepository) {
        this.gateLogRepository = gateLogRepository;
        this.outpassRepository = outpassRepository;
    }

    public List<GateLog> getRecentLogs() {
        return gateLogRepository.findAllByOrderByLoggedAtDesc();
    }

    @Transactional
    public GateLog processGateScan(GateScanDto scanDto) {
        Outpass op = outpassRepository.findById(scanDto.getOutpassId())
                .orElseThrow(() -> new IllegalArgumentException("Outpass not found with ID: " + scanDto.getOutpassId()));

        LocalDateTime now = LocalDateTime.now();
        String type = scanDto.getScanType().toLowerCase();

        if ("exit".equals(type)) {
            if (op.getStatus() != OutpassStatus.APPROVED) {
                throw new IllegalStateException("Cannot check out! Outpass status is " + op.getStatus().getDescription());
            }

            op.setStatus(OutpassStatus.CHECKED_OUT);
            op.setCheckoutTime(now);
            outpassRepository.save(op);

            String logMsg = op.getName() + " (" + op.getId() + ") CHECKED OUT at Main Campus Gate 1";
            GateLog log = new GateLog(op.getId(), op.getName(), op.getRegNo(), "EXIT", logMsg);
            log.setLoggedAt(now);
            return gateLogRepository.save(log);

        } else if ("entry".equals(type)) {
            if (op.getStatus() != OutpassStatus.CHECKED_OUT) {
                throw new IllegalStateException("Cannot check in! Student has not checked out yet. Current status: " + op.getStatus().getDescription());
            }

            op.setStatus(OutpassStatus.CHECKED_IN);
            op.setCheckinTime(now);
            outpassRepository.save(op);

            String logMsg = op.getName() + " (" + op.getId() + ") CHECKED IN at Main Campus Gate 1";
            GateLog log = new GateLog(op.getId(), op.getName(), op.getRegNo(), "ENTRY", logMsg);
            log.setLoggedAt(now);
            return gateLogRepository.save(log);

        } else {
            throw new IllegalArgumentException("Invalid scan type: " + scanDto.getScanType());
        }
    }
}
