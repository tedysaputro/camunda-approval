package com.subrutin.camunda.service;

import com.subrutin.camunda.domain.PurchaseOrder;

public interface ApprovalLogService {

    /**
     * Create an approval log entry for a purchase order
     * 
     * @param po         the purchase order
     * @param approverId the ID of the person who approved/rejected
     * @param comment    comment about the approval/rejection/submission
     */
    void createApprovalLog(PurchaseOrder po, String approverId, String comment);
}
