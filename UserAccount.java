package com.hostelease.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reg number (Student/Advisor), phone number (Parent), or staff number (HOD/Warden)
    @Column(nullable = false, unique = true)
    private String identifier;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String role; // STUDENT, PARENT, ADVISOR, HOD, WARDEN

    private String department;

    // For parent: links to child's registration number
    @Column(name = "related_reg_no")
    private String relatedRegNo;

    public UserAccount() {}

    public UserAccount(String identifier, String password, String name, String role, String department, String relatedRegNo) {
        this.identifier = identifier;
        this.password = password;
        this.name = name;
        this.role = role.toUpperCase();
        this.department = department;
        this.relatedRegNo = relatedRegNo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role.toUpperCase(); }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRelatedRegNo() { return relatedRegNo; }
    public void setRelatedRegNo(String relatedRegNo) { this.relatedRegNo = relatedRegNo; }
}
