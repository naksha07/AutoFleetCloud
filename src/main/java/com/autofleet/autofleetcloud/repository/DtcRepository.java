package com.autofleet.autofleetcloud.repository;

import com.autofleet.autofleetcloud.entity.DiagnosticTroubleCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DtcRepository extends JpaRepository<DiagnosticTroubleCode, Long> {
}