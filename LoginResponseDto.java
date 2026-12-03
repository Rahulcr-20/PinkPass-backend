package com.hostelease.dto;

public class LoginResponseDto {

    private Long id;
    private String identifier;
    private String name;
    private String role;
    private String department;
    private String relatedRegNo;
    private String message;

    public LoginResponseDto() {}

    public LoginResponseDto(Long id, String identifier, String name, String role, String department, String relatedRegNo, String message) {
        this.id = id;
        this.identifier = identifier;
        this.name = name;
        this.role = role;
        this.department = department;
        this.relatedRegNo = relatedRegNo;
        this.message = message;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRelatedRegNo() { return relatedRegNo; }
    public void setRelatedRegNo(String relatedRegNo) { this.relatedRegNo = relatedRegNo; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
