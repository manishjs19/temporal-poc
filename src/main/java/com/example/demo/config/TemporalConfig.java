package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;

import com.example.demo.temporal.activity.DemoActivitiesImpl;
import com.example.demo.temporal.workflow.DemoWorkflowImpl;

@Configuration
public class TemporalConfig {
    
    @Value("${temporal.server.host}")
    private String temporalHost;
    
    @Value("${temporal.server.port}")
    private int temporalPort;
    
    @Value("${temporal.namespace}")
    private String namespace;
    
    @Value("${temporal.task.queue}")
    private String taskQueue;
    
    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        WorkflowServiceStubsOptions options = WorkflowServiceStubsOptions.newBuilder()
                .setTarget(temporalHost + ":" + temporalPort)
                .build();
        return WorkflowServiceStubs.newServiceStubs(options);
    }
    
    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs) {
        WorkflowClientOptions options = WorkflowClientOptions.newBuilder()
                .setNamespace(namespace)
                .build();
        return WorkflowClient.newInstance(serviceStubs, options);
    }
    
    @Bean
    public WorkerFactory workerFactory(WorkflowClient workflowClient) {
        return WorkerFactory.newInstance(workflowClient);
    }
    
    @Bean
    public Worker worker(WorkerFactory workerFactory, DemoActivitiesImpl activities) {
        Worker worker = workerFactory.newWorker(taskQueue);
        worker.registerWorkflowImplementationTypes(DemoWorkflowImpl.class);
        worker.registerActivitiesImplementations(activities);
        workerFactory.start();
        return worker;
    }
}
