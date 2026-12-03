package com.hostelease.repository;

import com.hostelease.model.Outpass;
import com.hostelease.model.OutpassStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutpassRepository extends JpaRepository<Outpass, String> {
    List<Outpass> findByRegNoOrderByCreatedAtDesc(String regNo);
    List<Outpass> findByStatusOrderByCreatedAtDesc(OutpassStatus status);
    List<Outpass> findAllByOrderByCreatedAtDesc();
}
