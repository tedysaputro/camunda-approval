package com.subrutin.camunda.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import com.subrutin.camunda.domain.PurchaseOrder;
import com.subrutin.camunda.domain.PurchaseOrderStatus;
import com.subrutin.camunda.repository.PurchaseOrderRepository;
import com.subrutin.camunda.service.ApprovalLogService;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Named("autoApproveDelegate")
public class AutoApproveDelegate implements JavaDelegate {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ApprovalLogService approvalLogService;

    public AutoApproveDelegate(
            PurchaseOrderRepository purchaseOrderRepository,
            ApprovalLogService approvalLogService) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.approvalLogService = approvalLogService;
    }

    @Override
    @Transactional
    public void execute(DelegateExecution execution) throws Exception {
        Long poId = (Long) execution.getVariable("poId");
        String poNumber = (String) execution.getVariable("poNumber");

        Log.infof("Auto-approving purchase order: %s (ID: %d)", poNumber, poId);

        // Find and update purchase order
        PurchaseOrder po = purchaseOrderRepository.findByIdOptional(poId)
                .orElseThrow(() -> new RuntimeException("Purchase order not found: " + poId));

        po.setStage(com.subrutin.camunda.domain.PurchaseOrderStage.COMPLETED);
        po.setStatus(PurchaseOrderStatus.APPROVED);
        po.setUpdatedAt(java.time.LocalDateTime.now());
        purchaseOrderRepository.persist(po);

        // Create approval log for auto-approval
        approvalLogService.createApprovalLog(po, "SYSTEM", "Auto-approved (amount < 10M)");

        Log.infof("Purchase order %s auto-approved successfully", poNumber);
    }
}
