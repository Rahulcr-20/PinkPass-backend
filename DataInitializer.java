package com.hostelease.config;

import com.hostelease.model.GateLog;
import com.hostelease.model.Outpass;
import com.hostelease.model.OutpassStatus;
import com.hostelease.model.Student;
import com.hostelease.model.UserAccount;
import com.hostelease.repository.GateLogRepository;
import com.hostelease.repository.OutpassRepository;
import com.hostelease.repository.StudentRepository;
import com.hostelease.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDatabase(
            StudentRepository studentRepo,
            OutpassRepository outpassRepo,
            GateLogRepository gateRepo,
            UserAccountRepository userRepo) {
        return args -> {
            // Seed Default Student (Pooja - 2nd Year Mechatronics)
            if (studentRepo.findByRegNo("2026MT7042").isEmpty()) {
                Student student = new Student(
                        "Pooja",
                        "2026MT7042",
                        "Mechatronics",
                        "2nd Year",
                        "Sri Krishna College of Technology",
                        "+91 9876543210",
                        "9876543210",
                        "ADV2026",
                        "WRD2026",
                        "Room B-204",
                        "Ladies Hostel Block"
                );
                studentRepo.save(student);
            }

            // Seed User Accounts for All 5 Roles
            if (userRepo.count() == 0) {
                // 1. Student Login (Reg Number)
                userRepo.save(new UserAccount(
                        "2026MT7042",
                        "password123",
                        "Pooja",
                        "STUDENT",
                        "Mechatronics (2nd Year)",
                        null
                ));

                // 2. Parent Login (Phone Number)
                userRepo.save(new UserAccount(
                        "9876543210",
                        "password123",
                        "Suresh (Pooja's Parent)",
                        "PARENT",
                        null,
                        "2026MT7042"
                ));

                // 3. Advisor Login (Advisor Reg Number / Faculty ID)
                userRepo.save(new UserAccount(
                        "ADV2026",
                        "password123",
                        "Prof. K. Sundaram (Class Advisor)",
                        "ADVISOR",
                        "Mechatronics",
                        null
                ));

                // 4. HOD Login (HOD Number)
                userRepo.save(new UserAccount(
                        "HOD2026",
                        "password123",
                        "Dr. V. Ramanathan (HOD)",
                        "HOD",
                        "Mechatronics",
                        null
                ));

                // 5. Warden Login (Warden Number)
                userRepo.save(new UserAccount(
                        "WRD2026",
                        "password123",
                        "Mrs. R. Karunakaran (Hostel Warden)",
                        "WARDEN",
                        "Hostel Administration",
                        null
                ));
            }

            // Seed Initial Outpasses if empty
            if (outpassRepo.count() == 0) {
                Outpass op1 = new Outpass();
                op1.setId("OP-4809");
                op1.setName("Pooja");
                op1.setRegNo("2026MT7042");
                op1.setDepartment("Mechatronics");
                op1.setYearOfStudy("2nd Year");
                op1.setCollegeName("Sri Krishna College of Technology");
                op1.setType("Local Outpass");
                op1.setReason("Buy electronics project components at Town Hall market");
                op1.setDepartureDate(LocalDateTime.now().minusDays(5).withHour(15).withMinute(0));
                op1.setReturnDate(LocalDateTime.now().minusDays(5).withHour(19).withMinute(0));
                op1.setParentPhone("9876543210");
                op1.setAdvisorId("ADV2026");
                op1.setWardenId("WRD2026");
                op1.setConfirmedDepartureTime("3:12 PM");
                op1.setStatus(OutpassStatus.CHECKED_IN);
                op1.setOtp("8899");
                op1.setCheckoutTime(LocalDateTime.now().minusDays(5).withHour(15).withMinute(12));
                op1.setCheckinTime(LocalDateTime.now().minusDays(5).withHour(18).withMinute(45));
                op1.setCreatedAt(LocalDateTime.now().minusDays(6));
                outpassRepo.save(op1);
            }

            // Seed Initial Gate Logs if empty
            if (gateRepo.count() == 0) {
                GateLog g1 = new GateLog("OP-4809", "Pooja", "2026MT7042", "EXIT", "Pooja (OP-4809) CHECKED OUT of Main Gate");
                g1.setLoggedAt(LocalDateTime.now().minusDays(5).withHour(15).withMinute(12));
                gateRepo.save(g1);

                GateLog g2 = new GateLog("OP-4809", "Pooja", "2026MT7042", "ENTRY", "Pooja (OP-4809) CHECKED IN at Main Gate");
                g2.setLoggedAt(LocalDateTime.now().minusDays(5).withHour(18).withMinute(45));
                gateRepo.save(g2);
            }
        };
    }
}
