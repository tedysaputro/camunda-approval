package com.subrutin.camunda.config;

import java.io.InputStream;

import org.camunda.bpm.engine.RepositoryService;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class BpmnDeploymentConfig {

    private final RepositoryService repositoryService;

    public BpmnDeploymentConfig(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    void onStart(@Observes StartupEvent ev) {
        try {
            Log.info("Starting manual BPMN deployment...");

            // Load BPMN from resources
            InputStream bpmnStream = getClass()
                    .getClassLoader()
                    .getResourceAsStream("purchase-order-approval.bpmn");

            if (bpmnStream == null) {
                Log.error("BPMN file not found in resources!");
                return;
            }

            // Deploy to Camunda
            repositoryService.createDeployment()
                    .addInputStream("purchase-order-approval.bpmn", bpmnStream)
                    .name("Recruitment Process")
                    .deploy();

            Log.info("BPMN deployed successfully!");

            // Verify deployment
            long count = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionKey("recruitment_process")
                    .count();

            Log.infof("Process definitions found: %d", count);

        } catch (Exception e) {
            Log.error("Failed to deploy BPMN", e);
        }
    }
}
