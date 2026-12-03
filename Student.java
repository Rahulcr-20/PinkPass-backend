package com.hostelease.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "reg_no", nullable = false, unique = true)
    private String regNo;

    @Column(nullable = false)
    private String department;

    @Column(name = "year_of_study")
    private String yearOfStudy; // e.g. "2nd Year"

    @Column(name = "college_name")
    private String collegeName; // e.g. "Sri Krishna College of Technology"

    @Column(nullable = false)
    private String phone;

    @Column(name = "parent_phone", nullable = false)
    private String parentPhone;

    @Column(name = "advisor_id")
    private String advisorId; // e.g. "ADV2026"

    @Column(name = "warden_id")
    private String wardenId; // e.g. "WRD2026"

    @Column(name = "room_no")
    private String roomNo;

    @Column(name = "hostel_block")
    private String hostelBlock;

    public Student() {}

    public Student(String name, String regNo, String department, String yearOfStudy, String collegeName, String phone, String parentPhone, String advisorId, String wardenId, String roomNo, String hostelBlock) {
        this.name = name;
        this.regNo = regNo;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.collegeName = collegeName;
        this.phone = phone;
        this.parentPhone = parentPhone;
        this.advisorId = advisorId;
        this.wardenId = wardenId;
        this.roomNo = roomNo;
        this.hostelBlock = hostelBlock;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(String yearOfStudy) { this.yearOfStudy = yearOfStudy; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getParentPhone() { return parentPhone; }
    public void setParentPhone(String parentPhone) { this.parentPhone = parentPhone; }

    public String getAdvisorId() { return advisorId; }
    public void setAdvisorId(String advisorId) { this.advisorId = advisorId; }

    public String getWardenId() { return wardenId; }
    public void setWardenId(String wardenId) { this.wardenId = wardenId; }

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }

    public String getHostelBlock() { return hostelBlock; }
    public void setHostelBlock(String hostelBlock) { this.hostelBlock = hostelBlock; }
}
