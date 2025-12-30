package com.subrutin.camunda.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.task.Task;

import com.subrutin.camunda.domain.PurchaseOrder;
import com.subrutin.camunda.service.CamundaService;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CamundaServiceImpl implements CamundaService {

    private static final String PROCESS_KEY = "po-approval";

    private final RuntimeService runtimeService;
    private final TaskService taskService;

    public CamundaServiceImpl(RuntimeService runtimeService, TaskService taskService) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
    }

    @Override
    public String startPurchaseOrderApprovalProcess(PurchaseOrder po) {
        Log.infof("Starting Camunda process for PO: %s", po.getPoNumber());

        Map<String, Object> variables = buildProcessVariables(po);

        String processInstanceId = runtimeService
                .startProcessInstanceByKey(PROCESS_KEY, variables)
                .getProcessInstanceId();

        Log.infof("Camunda process started with instance ID: %s", processInstanceId);

        return processInstanceId;
    }

    @Override
    public Map<String, Object> buildProcessVariables(PurchaseOrder po) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("poId", po.getId());
        variables.put("poNumber", po.getPoNumber());
        variables.put("vendorName", po.getVendorName());
        variables.put("amount", po.getAmount());
        variables.put("department", po.getDepartement());
        variables.put("requesterId", po.getRequesterId());
        variables.put("managerId", po.getManagerId());
        variables.put("priority", po.getPriority());
        return variables;
    }

    @Override
    public List<Task> getTasksByAssignee(String assignee) {
        Log.infof("Querying tasks for assignee: %s", assignee);

        return taskService.createTaskQuery()
                .taskAssignee(assignee)
                .processDefinitionKey(PROCESS_KEY)
                .active()
                .orderByTaskCreateTime()
                .desc()
                .list();
    }

    @Override
    public Task getTaskById(String taskId) {
        return taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();
    }

    @Override
    public Map<String, Object> getTaskVariables(String taskId) {
        return taskService.getVariables(taskId);
    }
}
