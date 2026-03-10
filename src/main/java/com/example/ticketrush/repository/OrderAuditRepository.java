package com.example.ticketrush.repository;

import com.example.ticketrush.entity.OrderAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAuditRepository extends JpaRepository<OrderAudit, Long> {
}
