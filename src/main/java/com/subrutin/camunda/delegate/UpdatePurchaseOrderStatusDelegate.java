package com.subrutin.camunda.delegate;

import java.time.LocalDateTime;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import com.subrutin.camunda.domain.PurchaseOrder;
import com.subrutin.camunda.domain.PurchaseOrderStage;
import com.subrutin.camunda.domain.PurchaseOrderStatus;
import com.subrutin.camunda.repository.PurchaseOrderRepository;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Named("updatePurchaseOrderStatusDelegate")
public class UpdatePurchaseOrderStatusDelegate implements JavaDelegate {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public UpdatePurchaseOrderStatusDelegate(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Override
    @Transactional
    public void execute(DelegateExecution execution) throws Exception {
        Long poId = (Long) execution.getVariable("poId");
        String poNumber = (String) execution.getVariable("poNumber");
        Boolean isApproved = (Boolean) execution.getVariable("approved");

        Log.infof("Updating status for PO: %s (ID: %d), approved: %s", poNumber, poId, isApproved);

        PurchaseOrder po = purchaseOrderRepository.findByIdOptional(poId)
                .orElseThrow(() -> new RuntimeException("Purchase order not found: " + poId));

        // Update status based on approval decision
        if (Boolean.TRUE.equals(isApproved)) {
            po.setStatus(PurchaseOrderStatus.APPROVED);
        } else {
            po.setStatus(PurchaseOrderStatus.REJECTED);
        }

        // Set stage to COMPLETED
        po.setStage(PurchaseOrderStage.COMPLETED);
        po.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.persist(po);

        Log.infof("Purchase order %s updated - Status: %s, Stage: COMPLETED",
                poNumber, po.getStatus());
    }
}
