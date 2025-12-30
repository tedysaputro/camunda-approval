package com.subrutin.camunda.service;

import java.util.List;
import java.util.Map;

import org.camunda.bpm.engine.task.Task;

import com.subrutin.camunda.domain.PurchaseOrder;

public interface CamundaService {

    /**
     * Start a Camunda process instance for purchase order approval
     * 
     * @param po the purchase order entity
     * @return the process instance ID
     */
    String startPurchaseOrderApprovalProcess(PurchaseOrder po);

    /**
     * Build process variables from purchase order
     * 
     * @param po the purchase order entity
     * @return map of process variables
     */
    Map<String, Object> buildProcessVariables(PurchaseOrder po);

    /**
     * Get tasks assigned to a specific user for the PO approval process
     * 
     * @param assignee the user ID
     * @return list of Camunda tasks
     */
    List<Task> getTasksByAssignee(String assignee);

    /**
     * Get a task by ID
     * 
     * @param taskId the task ID
     * @return the Camunda task or null if not found
     */
    Task getTaskById(String taskId);

    /**
     * Get process variables for a task
     * 
     * @param taskId the task ID
     * @return map of process variables
     */
    Map<String, Object> getTaskVariables(String taskId);
}
