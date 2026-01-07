package com.example.demo.temporal.workflow;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.demo.model.DummyApiResponse;
import com.example.demo.temporal.activity.DemoActivities;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;

public class DemoWorkflowImpl implements DemoWorkflow {
    
    private static final Logger logger = LoggerFactory.getLogger(DemoWorkflowImpl.class);
    
    private final DemoActivities activities;
    
    public DemoWorkflowImpl() {
        // Configure comprehensive retry policy with exponential backoff
        RetryOptions retryOptions = RetryOptions.newBuilder()
                // Initial wait time before first retry (1 second)
                .setInitialInterval(Duration.ofSeconds(1))
                // Exponential backoff multiplier (doubles each retry: 1s, 2s, 4s, 8s...)
                .setBackoffCoefficient(2.0)
                // Cap maximum wait time between retries (100 seconds)
                .setMaximumInterval(Duration.ofSeconds(100))
                // Maximum number of retry attempts (5 attempts total)
                .setMaximumAttempts(5)
                // Don't retry on certain exceptions (e.g., validation errors)
                .setDoNotRetry(IllegalArgumentException.class.getName(),
                              NullPointerException.class.getName())
                .build();
        
        ActivityOptions activityOptions = ActivityOptions.newBuilder()
                // Maximum time for activity to complete from start to finish
                .setStartToCloseTimeout(Duration.ofSeconds(60))
                // Maximum time from scheduling to completion (including retries)
                .setScheduleToCloseTimeout(Duration.ofSeconds(120))
                // Apply retry policy
                .setRetryOptions(retryOptions)
                .build();
        
        this.activities = Workflow.newActivityStub(DemoActivities.class, activityOptions);
    }
    
    @Override
    public String executeWorkflow() {
        logger.info("Temporal workflow started");
        
        // Activity 1: Call dummy API
        DummyApiResponse apiResponse = activities.callDummyApi();
        logger.info("API call completed, received response: {}", apiResponse);
        
        // Activity 2: Send message to MQ
        String message = String.format("API Response - ID: %d, Title: %s", 
                                      apiResponse.getId(), 
                                      apiResponse.getTitle());
        activities.sendMessage(message);
        logger.info("Message sent to MQ successfully");
        
        return "Workflow completed successfully";
    }
}
