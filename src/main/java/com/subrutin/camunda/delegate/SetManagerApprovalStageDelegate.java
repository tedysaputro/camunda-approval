package com.subrutin.camunda.delegate;

import java.time.LocalDateTime;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import com.subrutin.camunda.domain.PurchaseOrder;
import com.subrutin.camunda.domain.PurchaseOrderStage;
import com.subrutin.camunda.repository.PurchaseOrderRepository;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Named("setManagerApprovalStageDelegate")
public class SetManagerApprovalStageDelegate implements JavaDelegate {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public SetManagerApprovalStageDelegate(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Override
    @Transactional
    public void execute(DelegateExecution execution) throws Exception {
        Long poId = (Long) execution.getVariable("poId");
        String poNumber = (String) execution.getVariable("poNumber");

        Log.infof("Setting stage to MANAGER_APPROVAL for PO: %s (ID: %d)", poNumber, poId);

        PurchaseOrder po = purchaseOrderRepository.findByIdOptional(poId)
                .orElseThrow(() -> new RuntimeException("Purchase order not found: " + poId));

        po.setStage(PurchaseOrderStage.MANAGER_APPROVAL);
        po.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.persist(po);

        Log.infof("Purchase order %s stage updated to MANAGER_APPROVAL", poNumber);
    }
}
