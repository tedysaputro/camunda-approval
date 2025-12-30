package com.subrutin.camunda.service;

import java.util.List;

import com.subrutin.camunda.dto.CompleteTaskRequestDTO;
import com.subrutin.camunda.dto.CreatePurchaseOrderRequestDTO;
import com.subrutin.camunda.dto.PurchaseOrderResponseDTO;
import com.subrutin.camunda.dto.PurchaseOrderStatusResponseDTO;
import com.subrutin.camunda.dto.TaskResponseDTO;

public interface PurchaseOrderService {

    /**
     * Create a new purchase order and start the Camunda approval process
     * 
     * @param request the purchase order creation request
     * @return the purchase order response with process instance ID
     */
    PurchaseOrderResponseDTO createPurchaseOrder(CreatePurchaseOrderRequestDTO request);

    /**
     * Get all tasks assigned to a specific user
     * 
     * @param assignee the user ID assigned to tasks
     * @return list of tasks with purchase order details
     */
    List<TaskResponseDTO> getTasksByAssignee(String assignee);

    /**
     * Complete a task with approval/rejection decision
     * 
     * @param taskId  the task ID to complete
     * @param request the completion request with approval decision
     */
    void completeTask(String taskId, CompleteTaskRequestDTO request);

    /**
     * Get purchase order status by PO number
     * 
     * @param poNumber the purchase order number
     * @return the purchase order status information
     */
    PurchaseOrderStatusResponseDTO getPurchaseOrderStatus(String poNumber);
}
