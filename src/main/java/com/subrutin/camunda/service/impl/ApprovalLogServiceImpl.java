package com.subrutin.camunda.service.impl;

import java.time.LocalDateTime;

import com.subrutin.camunda.domain.ApprovalLog;
import com.subrutin.camunda.domain.PurchaseOrder;
import com.subrutin.camunda.repository.ApprovalLogRepository;
import com.subrutin.camunda.service.ApprovalLogService;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ApprovalLogServiceImpl implements ApprovalLogService {

    private final ApprovalLogRepository approvalLogRepository;

    public ApprovalLogServiceImpl(ApprovalLogRepository approvalLogRepository) {
        this.approvalLogRepository = approvalLogRepository;
    }

    @Override
    @Transactional
    public void createApprovalLog(PurchaseOrder po, String approverId, String comment) {
        Log.infof("Creating approval log for PO %s by %s",
                po.getPoNumber(), approverId);

        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setPo(po);
        approvalLog.setApproverId(approverId);
        approvalLog.setComment(comment);
        approvalLog.setCreatedAt(LocalDateTime.now());

        approvalLogRepository.persist(approvalLog);

        Log.infof("Approval log created successfully for PO %s", po.getPoNumber());
    }
}
