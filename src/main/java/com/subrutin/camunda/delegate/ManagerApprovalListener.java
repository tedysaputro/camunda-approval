package com.subrutin.camunda.delegate;

import org.camunda.bpm.engine.delegate.DelegateTask;
import org.camunda.bpm.engine.delegate.TaskListener;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

/**
 * Task listener for manager approval task.
 * This listener only handles SIDE EFFECTS (logging, notifications).
 * Business logic (status/stage updates) is handled by separate service task
 * delegates.
 */
@ApplicationScoped
@Named("managerApprovalListener")
public class ManagerApprovalListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {
        String poNumber = (String) delegateTask.getVariable("poNumber");
        String eventName = delegateTask.getEventName();
        String assignee = delegateTask.getAssignee();

        // Handle different task events - ONLY for side effects
        switch (eventName) {
            case "create":
                Log.infof("📋 Manager approval task created for PO: %s, assigned to: %s",
                        poNumber, assignee);
                // TODO: Send email notification to manager
                // TODO: Send push notification
                break;

            case "assignment":
                Log.infof("👤 Manager approval task reassigned for PO: %s to: %s",
                        poNumber, assignee);
                // TODO: Notify new assignee
                break;

            case "complete":
                String approver = delegateTask.getAssignee();
                Log.infof("✅ Manager %s completed approval task for PO: %s",
                        approver, poNumber);
                // TODO: Send notification to requester
                break;

            case "delete":
                Log.infof("❌ Manager approval task deleted for PO: %s", poNumber);
                break;

            default:
                Log.debugf("Task event '%s' for PO: %s", eventName, poNumber);
        }
    }
}
