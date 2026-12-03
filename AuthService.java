package com.hostelease.service;

import com.hostelease.dto.LoginRequestDto;
import com.hostelease.dto.LoginResponseDto;
import com.hostelease.dto.StudentRegisterDto;
import com.hostelease.model.Student;
import com.hostelease.model.UserAccount;
import com.hostelease.repository.StudentRepository;
import com.hostelease.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final StudentRepository studentRepository;

    public AuthService(UserAccountRepository userAccountRepository, StudentRepository studentRepository) {
        this.userAccountRepository = userAccountRepository;
        this.studentRepository = studentRepository;
    }

    public LoginResponseDto authenticate(LoginRequestDto req) {
        String trimmedIdentifier = req.getIdentifier().trim();
        Optional<UserAccount> userOpt = userAccountRepository.findByIdentifier(trimmedIdentifier);

        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid login credentials. User not found with ID/Number: " + trimmedIdentifier);
        }

        UserAccount user = userOpt.get();

        // Validate role if passed
        if (req.getRole() != null && !req.getRole().isBlank()) {
            if (!user.getRole().equalsIgnoreCase(req.getRole().trim())) {
                throw new IllegalArgumentException("This account is registered as " + user.getRole() + ", not " + req.getRole().toUpperCase());
            }
        }

        // Validate password
        if (!user.getPassword().equals(req.getPassword())) {
            throw new IllegalArgumentException("Invalid password. Please check and try again.");
        }

        return new LoginResponseDto(
                user.getId(),
                user.getIdentifier(),
                user.getName(),
                user.getRole(),
                user.getDepartment(),
                user.getRelatedRegNo(),
                "Login successful"
        );
    }

    @Transactional
    public LoginResponseDto registerStudent(StudentRegisterDto dto) {
        String regNo = dto.getRegNo().trim().toUpperCase();

        if (userAccountRepository.findByIdentifier(regNo).isPresent()) {
            throw new IllegalArgumentException("Registration Number already registered: " + regNo);
        }

        // 1. Create Student profile
        Student student = new Student(
                dto.getName(),
                regNo,
                dto.getDepartment(),
                dto.getYearOfStudy() != null ? dto.getYearOfStudy() : "2nd Year",
                dto.getCollegeName(),
                dto.getPhone(),
                dto.getParentPhone(),
                dto.getAdvisorId() != null ? dto.getAdvisorId() : "ADV2026",
                dto.getWardenId() != null ? dto.getWardenId() : "WRD2026",
                "Room A-102",
                "Main Hostel Block"
        );
        studentRepository.save(student);

        // 2. Create UserAccount
        UserAccount account = new UserAccount(
                regNo,
                dto.getPassword(),
                dto.getName(),
                "STUDENT",
                dto.getDepartment(),
                null
        );
        userAccountRepository.save(account);

        // 3. Ensure Parent account exists for parentPhone
        if (userAccountRepository.findByIdentifier(dto.getParentPhone()).isEmpty()) {
            UserAccount parentAccount = new UserAccount(
                    dto.getParentPhone(),
                    "password123",
                    dto.getName() + "'s Parent",
                    "PARENT",
                    null,
                    regNo
            );
            userAccountRepository.save(parentAccount);
        }

        return new LoginResponseDto(
                account.getId(),
                account.getIdentifier(),
                account.getName(),
                account.getRole(),
                account.getDepartment(),
                null,
                "Account created successfully"
        );
    }
}
