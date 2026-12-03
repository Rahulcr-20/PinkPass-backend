package com.hostelease.dto;

import jakarta.validation.constraints.NotBlank;

public class OtpVerificationDto {

    @NotBlank(message = "OTP cannot be blank")
    private String otp;

    public OtpVerificationDto() {}

    public OtpVerificationDto(String otp) {
        this.otp = otp;
    }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
