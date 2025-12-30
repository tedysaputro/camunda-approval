package com.subrutin.camunda.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.task.Task;

import com.subrutin.camunda.domain.PurchaseOrder;
import com.subrutin.camunda.domain.PurchaseOrderStage;
import com.subrutin.camunda.domain.PurchaseOrderStatus;
import com.subrutin.camunda.dto.CompleteTaskRequestDTO;
import com.subrutin.camunda.dto.CreatePurchaseOrderRequestDTO;
import com.subrutin.camunda.dto.PurchaseOrderResponseDTO;
import com.subrutin.camunda.dto.PurchaseOrderStatusResponseDTO;
import com.subrutin.camunda.dto.TaskResponseDTO;
import com.subrutin.camunda.repository.PurchaseOrderRepository;
import com.subrutin.camunda.service.ApprovalLogService;
import com.subrutin.camunda.service.CamundaService;
import com.subrutin.camunda.service.PurchaseOrderService;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

@ApplicationScoped
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

        private final PurchaseOrderRepository purchaseOrderRepository;
        private final ApprovalLogService approvalLogService;
        private final CamundaService camundaService;
        private final TaskService taskService;

        public PurchaseOrderServiceImpl(
                        PurchaseOrderRepository purchaseOrderRepository,
                        ApprovalLogService approvalLogService,
                        CamundaService camundaService,
                        TaskService taskService) {
                this.purchaseOrderRepository = purchaseOrderRepository;
                this.approvalLogService = approvalLogService;
                this.camundaService = camundaService;
                this.taskService = taskService;
        }

        @Override
        @Transactional
        public PurchaseOrderResponseDTO createPurchaseOrder(CreatePurchaseOrderRequestDTO request) {
                Log.infof("Creating purchase order: %s", request.poNumber());

                // Check if PO number already exists
                if (purchaseOrderRepository.existsByPoNumber(request.poNumber())) {
                        throw new BadRequestException(
                                        "Purchase order with number " + request.poNumber() + " already exists");
                }

                // Create and persist purchase order entity
                PurchaseOrder po = new PurchaseOrder();
                po.setPoNumber(request.poNumber());
                po.setVendorName(request.vendorName());
                po.setAmount(request.amount());
                po.setDepartement(request.department());
                po.setRequesterId(request.requesterId());
                po.setManagerId(request.managerId());
                po.setPriority(request.priority());
                po.setStatus(PurchaseOrderStatus.PENDING);
                po.setStage(PurchaseOrderStage.SUBMITTED);
                po.setCreatedAt(LocalDateTime.now());
                po.setUpdatedAt(LocalDateTime.now());

                purchaseOrderRepository.persist(po);

                Log.infof("Purchase order saved with ID: %d", po.getId());

                // Create audit log for submission
                approvalLogService.createApprovalLog(po, request.requesterId(), "Purchase order submitted");

                // Start Camunda process using service
                String processInstanceId = camundaService.startPurchaseOrderApprovalProcess(po);

                // Update PO with process instance ID
                po.setProcessInstanceId(processInstanceId);
                purchaseOrderRepository.persist(po);

                // Create response
                return new PurchaseOrderResponseDTO(
                                po.getPoNumber(),
                                po.getStatus().name(),
                                processInstanceId);
        }

        @Override
        public List<TaskResponseDTO> getTasksByAssignee(String assignee) {
                Log.infof("Fetching tasks for assignee: %s", assignee);

                // Query Camunda tasks via CamundaService
                List<Task> tasks = camundaService.getTasksByAssignee(assignee);

                Log.infof("Found %d tasks for assignee: %s", tasks.size(), assignee);

                // Map tasks to DTOs with PO details (business concern)
                return tasks.stream()
                                .map(task -> {
                                        // Get process variables via CamundaService
                                        Map<String, Object> variables = camundaService.getTaskVariables(task.getId());

                                        // Convert Date to LocalDateTime for dueDate
                                        LocalDateTime dueDate = task.getDueDate() != null
                                                        ? LocalDateTime.ofInstant(task.getDueDate().toInstant(),
                                                                        ZoneId.systemDefault())
                                                        : null;

                                        LocalDateTime created = LocalDateTime.ofInstant(
                                                        task.getCreateTime().toInstant(),
                                                        ZoneId.systemDefault());

                                        return new TaskResponseDTO(
                                                        task.getId(),
                                                        task.getName(),
                                                        task.getProcessInstanceId(),
                                                        created,
                                                        dueDate,
                                                        task.getPriority(),
                                                        task.getAssignee(),
                                                        // PO details from variables
                                                        (String) variables.get("poNumber"),
                                                        (String) variables.get("vendorName"),
                                                        (java.math.BigDecimal) variables.get("amount"),
                                                        (String) variables.get("department"),
                                                        (String) variables.get("requesterId"));
                                })
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public void completeTask(String taskId, CompleteTaskRequestDTO request) {
                Log.infof("Completing task %s with approval: %b", taskId, request.approved());

                // Verify task exists via CamundaService
                Task task = camundaService.getTaskById(taskId);

                if (task == null) {
                        throw new BadRequestException("Task not found: " + taskId);
                }

                // Get process variables to retrieve PO ID
                Map<String, Object> processVariables = camundaService.getTaskVariables(taskId);
                Long poId = (Long) processVariables.get("poId");

                if (poId == null) {
                        throw new BadRequestException("PO ID not found in process variables");
                }

                // Get the purchase order
                PurchaseOrder po = purchaseOrderRepository.findByIdOptional(poId)
                                .orElseThrow(() -> new BadRequestException("Purchase order not found: " + poId));

                // Create approval log using service
                approvalLogService.createApprovalLog(po, task.getAssignee(), request.comment());

                // Prepare variables for task completion
                Map<String, Object> variables = new HashMap<>();
                variables.put("approved", request.approved());

                if (request.comment() != null && !request.comment().isBlank()) {
                        variables.put("comment", request.comment());
                }

                // Complete the Camunda task
                taskService.complete(taskId, variables);

                Log.infof("Task %s completed successfully", taskId);
        }

        @Override
        public PurchaseOrderStatusResponseDTO getPurchaseOrderStatus(String poNumber) {
                Log.infof("Fetching status for purchase order: %s", poNumber);

                // Find purchase order by PO number
                PurchaseOrder po = purchaseOrderRepository.findByPoNumber(poNumber)
                                .orElseThrow(() -> new BadRequestException("Purchase order not found: " + poNumber));

                // Map to response DTO
                return new PurchaseOrderStatusResponseDTO(
                                po.getPoNumber(),
                                po.getVendorName(),
                                po.getAmount(),
                                po.getDepartement(),
                                po.getRequesterId(),
                                po.getManagerId(),
                                po.getStatus().name(),
                                po.getStage().name(),
                                po.getProcessInstanceId(),
                                po.getCreatedAt(),
                                po.getUpdatedAt());
        }
}
