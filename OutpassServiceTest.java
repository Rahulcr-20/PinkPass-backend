package com.hostelease.service;

import com.hostelease.dto.ApprovalDecisionDto;
import com.hostelease.dto.CreateOutpassDto;
import com.hostelease.dto.DepartureTimeDto;
import com.hostelease.model.Outpass;
import com.hostelease.model.OutpassStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class OutpassServiceTest {

    @Autowired
    private OutpassService outpassService;

    @Test
    @DisplayName("Applying an outpass generates a 4-digit OTP and starts at PARENT_PENDING")
    void testApplyOutpassGeneratesOtp() {
        CreateOutpassDto dto = new CreateOutpassDto();
        dto.setName("Pooja");
        dto.setRegNo("2026MT7042");
        dto.setType("Home Visit");
        dto.setReason("Weekend Festival");
        dto.setDepartureDate(LocalDateTime.now().plusDays(1));
        dto.setReturnDate(LocalDateTime.now().plusDays(3));

        Outpass outpass = outpassService.applyOutpass(dto);

        assertNotNull(outpass.getId());
        assertEquals(OutpassStatus.PARENT_PENDING, outpass.getStatus());
        assertNotNull(outpass.getOtp());
        assertEquals(4, outpass.getOtp().length(), "OTP must be 4 digits");
    }

    @Test
    @DisplayName("Parent verification fails if wrong OTP is provided")
    void testParentVerificationFailsWithWrongOtp() {
        CreateOutpassDto dto = new CreateOutpassDto();
        dto.setName("Pooja");
        dto.setRegNo("2026MT7042");
        dto.setType("Medical");
        dto.setReason("Dentist Appointment");
        dto.setDepartureDate(LocalDateTime.now().plusDays(1));
        dto.setReturnDate(LocalDateTime.now().plusDays(2));

        Outpass outpass = outpassService.applyOutpass(dto);

        // Attempt verify with incorrect OTP
        assertThrows(IllegalArgumentException.class, () -> {
            outpassService.verifyParentOtp(outpass.getId(), "0000");
        });

        // Status should still be PARENT_PENDING
        Outpass unchanged = outpassService.getOutpassById(outpass.getId()).orElseThrow();
        assertEquals(OutpassStatus.PARENT_PENDING, unchanged.getStatus());
    }

    @Test
    @DisplayName("Complete Outpass Lifecycle: OTP Parent Verification -> Advisor -> HOD -> Departure Time -> Warden")
    void testCompleteOutpassApprovalLifecycle() {
        // Step 1: Student Applies Outpass
        CreateOutpassDto dto = new CreateOutpassDto();
        dto.setName("Pooja");
        dto.setRegNo("2026MT7042");
        dto.setType("Official Visit");
        dto.setReason("Hackathon Participation");
        dto.setDepartureDate(LocalDateTime.now().plusDays(2));
        dto.setReturnDate(LocalDateTime.now().plusDays(4));

        Outpass op = outpassService.applyOutpass(dto);
        String passId = op.getId();
        String generatedOtp = op.getOtp();
        assertEquals(OutpassStatus.PARENT_PENDING, op.getStatus());

        // Step 2: Parent Enters Correct OTP -> Advances to ADVISOR_PENDING
        Outpass parentApproved = outpassService.verifyParentOtp(passId, generatedOtp);
        assertEquals(OutpassStatus.ADVISOR_PENDING, parentApproved.getStatus());

        // Step 3: Class Advisor Reviews & Approves -> Advances to HOD_PENDING
        ApprovalDecisionDto advDecision = new ApprovalDecisionDto("advisor", "approve", "Academics verified");
        Outpass advApproved = outpassService.handleDecision(passId, advDecision);
        assertEquals(OutpassStatus.HOD_PENDING, advApproved.getStatus());

        // Step 4: HOD Approves -> Advances to DEPARTURE_TIME_PENDING
        ApprovalDecisionDto hodDecision = new ApprovalDecisionDto("hod", "approve", "Department permission granted");
        Outpass hodApproved = outpassService.handleDecision(passId, hodDecision);
        assertEquals(OutpassStatus.DEPARTURE_TIME_PENDING, hodApproved.getStatus());

        // Step 5: Student Submits Confirmed Departure Time -> Advances to WARDEN_PENDING
        DepartureTimeDto timeDto = new DepartureTimeDto("4:30 PM");
        Outpass timeConfirmed = outpassService.submitDepartureTime(passId, timeDto);
        assertEquals(OutpassStatus.WARDEN_PENDING, timeConfirmed.getStatus());
        assertEquals("4:30 PM", timeConfirmed.getConfirmedDepartureTime());

        // Step 6: Warden Grants Final Clearance -> Status APPROVED (QR Pass Issued)
        ApprovalDecisionDto wardenDecision = new ApprovalDecisionDto("warden", "approve", "Hostel clearance granted");
        Outpass finalCleared = outpassService.handleDecision(passId, wardenDecision);
        assertEquals(OutpassStatus.APPROVED, finalCleared.getStatus());
    }
}
