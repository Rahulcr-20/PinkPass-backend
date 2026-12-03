package com.hostelease.dto;

import jakarta.validation.constraints.NotBlank;

public class ApprovalDecisionDto {

    @NotBlank(message = "Role is required (parent, advisor, hod, warden)")
    private String role;

    @NotBlank(message = "Decision is required (approve, reject)")
    private String decision;

    private String reason;
    private String otp;

    public ApprovalDecisionDto() {}

    public ApprovalDecisionDto(String role, String decision, String reason) {
        this.role = role;
        this.decision = decision;
        this.reason = reason;
    }

    public ApprovalDecisionDto(String role, String decision, String reason, String otp) {
        this.role = role;
        this.decision = decision;
        this.reason = reason;
        this.otp = otp;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
