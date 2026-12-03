package com.hostelease.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gate_logs")
public class GateLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "outpass_id", length = 50)
    private String outpassId;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "reg_no")
    private String regNo;

    @Column(name = "scan_type", nullable = false)
    private String scanType; // EXIT or ENTRY

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "logged_at")
    private LocalDateTime loggedAt;

    @PrePersist
    protected void onCreate() {
        if (loggedAt == null) {
            loggedAt = LocalDateTime.now();
        }
    }

    public GateLog() {}

    public GateLog(String outpassId, String studentName, String regNo, String scanType, String message) {
        this.outpassId = outpassId;
        this.studentName = studentName;
        this.regNo = regNo;
        this.scanType = scanType;
        this.message = message;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOutpassId() { return outpassId; }
    public void setOutpassId(String outpassId) { this.outpassId = outpassId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public String getScanType() { return scanType; }
    public void setScanType(String scanType) { this.scanType = scanType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getLoggedAt() { return loggedAt; }
    public void setLoggedAt(LocalDateTime loggedAt) { this.loggedAt = loggedAt; }
}
