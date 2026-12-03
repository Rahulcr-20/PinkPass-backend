package com.hostelease.service;

import com.hostelease.dto.ApprovalDecisionDto;
import com.hostelease.dto.CreateOutpassDto;
import com.hostelease.dto.DepartureTimeDto;
import com.hostelease.model.Outpass;
import com.hostelease.model.OutpassStatus;
import com.hostelease.model.Student;
import com.hostelease.repository.OutpassRepository;
import com.hostelease.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class OutpassService {

    private final OutpassRepository outpassRepository;
    private final StudentRepository studentRepository;
    private final Random random = new Random();

    public OutpassService(OutpassRepository outpassRepository, StudentRepository studentRepository) {
        this.outpassRepository = outpassRepository;
        this.studentRepository = studentRepository;
    }

    public List<Outpass> getAllOutpasses() {
        return outpassRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Outpass> getOutpassesByRegNo(String regNo) {
        return outpassRepository.findByRegNoOrderByCreatedAtDesc(regNo);
    }

    public Optional<Outpass> getOutpassById(String id) {
        return outpassRepository.findById(id);
    }

    public List<Outpass> getOutpassesByStatus(OutpassStatus status) {
        return outpassRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    public Outpass applyOutpass(CreateOutpassDto dto) {
        if (dto.getReturnDate().isBefore(dto.getDepartureDate()) || dto.getReturnDate().isEqual(dto.getDepartureDate())) {
            throw new IllegalArgumentException("Return date must be strictly after departure date");
        }

        // Students can apply for multiple outpasses without restriction

        // Auto-fetch student profile defaults if available
        Optional<Student> studentOpt = studentRepository.findByRegNo(dto.getRegNo());
        String dept = dto.getDepartment();
        String year = dto.getYearOfStudy();
        String college = dto.getCollegeName();
        String parentPhone = dto.getParentPhone();
        String advId = dto.getAdvisorId();
        String wrdId = dto.getWardenId();

        if (studentOpt.isPresent()) {
            Student s = studentOpt.get();
            if (dept == null || dept.isBlank()) dept = s.getDepartment();
            if (year == null || year.isBlank()) year = s.getYearOfStudy();
            if (college == null || college.isBlank()) college = s.getCollegeName();
            if (parentPhone == null || parentPhone.isBlank()) parentPhone = s.getParentPhone();
            if (advId == null || advId.isBlank()) advId = s.getAdvisorId();
            if (wrdId == null || wrdId.isBlank()) wrdId = s.getWardenId();
        }

        Outpass outpass = new Outpass();
        outpass.setId("OP-" + (1000 + random.nextInt(9000)));
        outpass.setName(dto.getName());
        outpass.setRegNo(dto.getRegNo());
        outpass.setDepartment(dept != null ? dept : "Mechatronics");
        outpass.setYearOfStudy(year != null ? year : "2nd Year");
        outpass.setCollegeName(college != null ? college : "Engineering College");
        outpass.setType(dto.getType() != null && !dto.getType().isBlank() ? dto.getType() : "General Outpass");
        outpass.setReason(dto.getReason());
        outpass.setDepartureDate(dto.getDepartureDate());
        outpass.setReturnDate(dto.getReturnDate());
        outpass.setParentPhone(parentPhone != null ? parentPhone : "9876543210");
        outpass.setAdvisorId(advId != null ? advId : "ADV2026");
        outpass.setWardenId(wrdId != null ? wrdId : "WRD2026");

        // Sequence: 1. Student -> 2. Parent -> 3. Advisor -> 4. HOD -> 5. Warden
        outpass.setStatus(OutpassStatus.PARENT_PENDING);
        outpass.setOtp(String.valueOf(1000 + random.nextInt(9000)));
        outpass.setCreatedAt(LocalDateTime.now());

        return outpassRepository.save(outpass);
    }

    @Transactional
    public Outpass submitDepartureTime(String id, DepartureTimeDto timeDto) {
        Outpass outpass = outpassRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Outpass not found with ID: " + id));

        if (outpass.getStatus() != OutpassStatus.DEPARTURE_TIME_PENDING) {
            throw new IllegalStateException("Outpass is not awaiting departure time confirmation. Current status: " + outpass.getStatus());
        }

        outpass.setConfirmedDepartureTime(timeDto.getDepartureTime());
        // Forwarded to Hostel Warden!
        outpass.setStatus(OutpassStatus.WARDEN_PENDING);
        return outpassRepository.save(outpass);
    }

    @Transactional
    public Outpass handleDecision(String id, ApprovalDecisionDto decisionDto) {
        Outpass outpass = outpassRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Outpass not found with ID: " + id));

        String role = decisionDto.getRole().toLowerCase();
        boolean isApprove = "approve".equalsIgnoreCase(decisionDto.getDecision());

        switch (role) {
            case "parent":
                if (outpass.getStatus() != OutpassStatus.PARENT_PENDING) {
                    throw new IllegalStateException("Outpass is not currently awaiting parent permission.");
                }
                if (isApprove) {
                    // Parent approved -> OTP must match!
                    if (outpass.getOtp() != null && !outpass.getOtp().isBlank()) {
                        if (decisionDto.getOtp() == null || !outpass.getOtp().trim().equalsIgnoreCase(decisionDto.getOtp().trim())) {
                            throw new IllegalArgumentException("Invalid parent verification OTP. Approval requires entering the correct OTP sent to the parent.");
                        }
                    }
                    // Forward to Class Advisor
                    outpass.setStatus(OutpassStatus.ADVISOR_PENDING);
                } else {
                    outpass.setStatus(OutpassStatus.REJECTED);
                    outpass.setRejectReason("Denied by Parent: " +
                            (decisionDto.getReason() != null && !decisionDto.getReason().isBlank() ? decisionDto.getReason() : "Parent refused permission."));
                }
                break;

            case "advisor":
                if (outpass.getStatus() != OutpassStatus.ADVISOR_PENDING) {
                    throw new IllegalStateException("Outpass is not currently awaiting advisor review.");
                }
                if (isApprove) {
                    // Advisor verified -> Forward to HOD
                    outpass.setStatus(OutpassStatus.HOD_PENDING);
                } else {
                    outpass.setStatus(OutpassStatus.REJECTED);
                    outpass.setRejectReason("Rejected by Advisor: " +
                            (decisionDto.getReason() != null && !decisionDto.getReason().isBlank() ? decisionDto.getReason() : "Academic schedule conflict."));
                }
                break;

            case "hod":
                if (outpass.getStatus() != OutpassStatus.HOD_PENDING) {
                    throw new IllegalStateException("Outpass is not currently awaiting HOD authorization.");
                }
                if (isApprove) {
                    // HOD approved -> Prompt student for Departure Time before Warden
                    outpass.setStatus(OutpassStatus.DEPARTURE_TIME_PENDING);
                } else {
                    outpass.setStatus(OutpassStatus.REJECTED);
                    outpass.setRejectReason("Rejected by HOD: " +
                            (decisionDto.getReason() != null && !decisionDto.getReason().isBlank() ? decisionDto.getReason() : "Departmental constraints."));
                }
                break;

            case "warden":
                if (outpass.getStatus() != OutpassStatus.WARDEN_PENDING) {
                    throw new IllegalStateException("Outpass is not currently awaiting Warden clearance.");
                }
                if (isApprove) {
                    // Warden approved -> Official Digital Outpass & QR Code Generated!
                    outpass.setStatus(OutpassStatus.APPROVED);
                } else {
                    outpass.setStatus(OutpassStatus.REJECTED);
                    outpass.setRejectReason("Rejected by Warden: " +
                            (decisionDto.getReason() != null && !decisionDto.getReason().isBlank() ? decisionDto.getReason() : "Hostel security protocol."));
                }
                break;

            default:
                throw new IllegalArgumentException("Unsupported approval role: " + role);
        }

        return outpassRepository.save(outpass);
    }

    @Transactional
    public Outpass verifyParentOtp(String id, String otp) {
        Outpass outpass = outpassRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Outpass not found with ID: " + id));

        if (outpass.getStatus() != OutpassStatus.PARENT_PENDING) {
            throw new IllegalStateException("Outpass is not currently awaiting parent permission.");
        }

        if (outpass.getOtp() == null || !outpass.getOtp().trim().equalsIgnoreCase(otp != null ? otp.trim() : "")) {
            throw new IllegalArgumentException("Invalid parent verification OTP. Please enter the correct code sent to parent.");
        }

        // OTP verified -> Forward to Class Advisor
        outpass.setStatus(OutpassStatus.ADVISOR_PENDING);
        return outpassRepository.save(outpass);
    }

    @Transactional
    public void cancelOutpass(String id) {
        Outpass outpass = outpassRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Outpass not found with ID: " + id));

        if (outpass.getStatus() == OutpassStatus.PARENT_PENDING ||
            outpass.getStatus() == OutpassStatus.ADVISOR_PENDING ||
            outpass.getStatus() == OutpassStatus.HOD_PENDING ||
            outpass.getStatus() == OutpassStatus.DEPARTURE_TIME_PENDING ||
            outpass.getStatus() == OutpassStatus.WARDEN_PENDING) {
            outpassRepository.delete(outpass);
        } else {
            outpass.setStatus(OutpassStatus.REJECTED);
            outpass.setRejectReason("Cancelled by Student");
            outpassRepository.save(outpass);
        }
    }
}
