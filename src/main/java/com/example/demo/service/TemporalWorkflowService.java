package com.example.demo.service;

import com.example.demo.entity.WorkflowState;
import com.example.demo.repository.WorkflowStateRepository;
import com.example.demo.temporal.workflow.DemoWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TemporalWorkflowService {
    
    private static final Logger logger = LoggerFactory.getLogger(TemporalWorkflowService.class);
    
    private final WorkflowClient workflowClient;
    private final WorkflowStateRepository workflowStateRepository;
    
    @Value("${temporal.task.queue}")
    private String taskQueue;
    
    public TemporalWorkflowService(WorkflowClient workflowClient, 
                                   WorkflowStateRepository workflowStateRepository) {
        this.workflowClient = workflowClient;
        this.workflowStateRepository = workflowStateRepository;
    }
    
    public String startWorkflow() {
        String workflowId = "demo-workflow-" + UUID.randomUUID();
        
        // Configure workflow-level retry policy
        io.temporal.common.RetryOptions workflowRetryOptions = io.temporal.common.RetryOptions.newBuilder()
                .setInitialInterval(java.time.Duration.ofSeconds(2))
                .setBackoffCoefficient(2.0)
                .setMaximumInterval(java.time.Duration.ofSeconds(120))
                .setMaximumAttempts(3)
                .build();
        
        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(workflowId)
                .setTaskQueue(taskQueue)
                // Workflow execution timeout (max time for entire workflow including retries)
                .setWorkflowExecutionTimeout(java.time.Duration.ofSeconds(600))
                // Workflow run timeout (max time for a single workflow run)
                .setWorkflowRunTimeout(java.time.Duration.ofSeconds(300))
                // Workflow task timeout (max time for workflow task to be processed)
                .setWorkflowTaskTimeout(java.time.Duration.ofSeconds(10))
                // Retry options for the entire workflow
                .setRetryOptions(workflowRetryOptions)
                .build();
        
        DemoWorkflow workflow = workflowClient.newWorkflowStub(DemoWorkflow.class, options);
        
        // Save initial workflow state
        WorkflowState state = new WorkflowState();
        state.setWorkflowId(workflowId);
        state.setRunId(""); // Will be updated after start
        state.setStatus("STARTED");
        workflowStateRepository.save(state);
        
        // Start workflow asynchronously
        WorkflowClient.start(workflow::executeWorkflow);
        
        // Get run ID and update state
        WorkflowStub untypedWorkflow = WorkflowStub.fromTyped(workflow);
        String runId = untypedWorkflow.getExecution().getRunId();
        state.setRunId(runId);
        workflowStateRepository.save(state);
        
        logger.info("Started workflow with ID: {} and Run ID: {}", workflowId, runId);
        
        // Monitor workflow completion in background
        monitorWorkflowCompletion(workflowId, workflow);
        
        return workflowId;
    }
    
    private void monitorWorkflowCompletion(String workflowId, DemoWorkflow workflow) {
        new Thread(() -> {
            try {
                String result = workflow.executeWorkflow();
                updateWorkflowState(workflowId, "COMPLETED", result, null);
                logger.info("Workflow {} completed successfully", workflowId);
            } catch (Exception e) {
                updateWorkflowState(workflowId, "FAILED", null, e.getMessage());
                logger.error("Workflow {} failed: {}", workflowId, e.getMessage());
            }
        }).start();
    }
    
    private void updateWorkflowState(String workflowId, String status, String result, String error) {
        workflowStateRepository.findByWorkflowId(workflowId).ifPresent(state -> {
            state.setStatus(status);
            state.setResult(result);
            state.setError(error);
            if ("COMPLETED".equals(status) || "FAILED".equals(status)) {
                state.setCompletedAt(LocalDateTime.now());
            }
            workflowStateRepository.save(state);
        });
    }
    
    public WorkflowState getWorkflowState(String workflowId) {
        return workflowStateRepository.findByWorkflowId(workflowId)
                .orElseThrow(() -> new RuntimeException("Workflow not found: " + workflowId));
    }
}
