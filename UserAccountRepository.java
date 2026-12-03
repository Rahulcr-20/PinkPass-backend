package com.hostelease.repository;

import com.hostelease.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByIdentifier(String identifier);
    Optional<UserAccount> findByIdentifierAndRole(String identifier, String role);
}
