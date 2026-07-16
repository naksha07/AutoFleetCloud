package com.autofleet.autofleetcloud.repository;

import com.autofleet.autofleetcloud.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
}