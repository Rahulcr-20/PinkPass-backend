package com.hostelease.model;

public enum OutpassStatus {
    PARENT_PENDING("parent_pending", "Waiting for Parent Permission"),
    ADVISOR_PENDING("advisor_pending", "Waiting for Class Advisor Approval"),
    HOD_PENDING("hod_pending", "Pending HOD Departmental Authorization"),
    DEPARTURE_TIME_PENDING("departure_time_pending", "HOD Approved; Awaiting Departure Time Confirmation"),
    WARDEN_PENDING("warden_pending", "Departure Time Submitted; Awaiting Warden Clearance"),
    APPROVED("approved", "Approved (Official Digital Outpass Ready)"),
    CHECKED_OUT("checked_out", "Checked Out"),
    CHECKED_IN("checked_in", "Checked In (Completed)"),
    REJECTED("rejected", "Rejected");

    private final String code;
    private final String description;

    OutpassStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static OutpassStatus fromCode(String code) {
        if (code == null) return null;
        for (OutpassStatus status : values()) {
            if (status.code.equalsIgnoreCase(code) || status.name().equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null;
    }
}
