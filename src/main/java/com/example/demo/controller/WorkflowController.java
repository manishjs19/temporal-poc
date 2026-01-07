package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.WorkflowState;
import com.example.demo.service.TemporalWorkflowService;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
    
    private final TemporalWorkflowService temporalWorkflowService;
    
    public WorkflowController(TemporalWorkflowService temporalWorkflowService) {
        this.temporalWorkflowService = temporalWorkflowService;
    }
    
    @PostMapping("/execute")
    public ResponseEntity<Map<String, String>> executeWorkflow() {
        String workflowId = temporalWorkflowService.startWorkflow();
        return ResponseEntity.ok(Map.of(
                "message", "Workflow started successfully",
                "workflowId", workflowId
        ));
    }
    
    @GetMapping("/status/{workflowId}")
    public ResponseEntity<WorkflowState> getWorkflowStatus(@PathVariable String workflowId) {
        WorkflowState state = temporalWorkflowService.getWorkflowState(workflowId);
        return ResponseEntity.ok(state);
    }
}
