package com.hostelease.dto;

import jakarta.validation.constraints.NotBlank;

public class DepartureTimeDto {

    @NotBlank(message = "Departure time is required (e.g. '6:00 PM')")
    private String departureTime;

    public DepartureTimeDto() {}

    public DepartureTimeDto(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
}
