package com.project.hospitalmanagementsystem.repository;

import com.project.hospitalmanagementsystem.entity.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
}