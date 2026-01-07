package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.demo.model.DummyApiResponse;

@Service
public class WorkflowService {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkflowService.class);
    
    private final ApiService apiService;
    private final MessageService messageService;
    
    public WorkflowService(ApiService apiService, MessageService messageService) {
        this.apiService = apiService;
        this.messageService = messageService;
    }
    
    public void executeWorkflow() {
        logger.info("Starting workflow execution");
        
        // Step 1: Call dummy API
        DummyApiResponse apiResponse = apiService.callDummyApi();
        
        // Step 2: Send message to MQ topic
        String message = String.format("API Response - ID: %d, Title: %s", 
                                      apiResponse.getId(), 
                                      apiResponse.getTitle());
        messageService.sendMessage(message);
        
        logger.info("Workflow execution completed successfully");
    }
}
