package com.subrutin.camunda.repository;

import com.subrutin.camunda.domain.ApprovalLog;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ApprovalLogRepository implements PanacheRepository<ApprovalLog> {
}
