package com.hostelease.dto;

import jakarta.validation.constraints.NotBlank;

public class GateScanDto {

    @NotBlank(message = "Outpass ID is required")
    private String outpassId;

    @NotBlank(message = "Scan type is required (exit, entry)")
    private String scanType;

    public GateScanDto() {}

    public GateScanDto(String outpassId, String scanType) {
        this.outpassId = outpassId;
        this.scanType = scanType;
    }

    public String getOutpassId() { return outpassId; }
    public void setOutpassId(String outpassId) { this.outpassId = outpassId; }

    public String getScanType() { return scanType; }
    public void setScanType(String scanType) { this.scanType = scanType; }
}
