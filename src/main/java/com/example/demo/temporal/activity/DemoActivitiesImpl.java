package com.example.demo.temporal.activity;

import org.springframework.stereotype.Component;

import com.example.demo.model.DummyApiResponse;
import com.example.demo.service.ApiService;
import com.example.demo.service.MessageService;

@Component
public class DemoActivitiesImpl implements DemoActivities {
    
    private final ApiService apiService;
    private final MessageService messageService;
    
    public DemoActivitiesImpl(ApiService apiService, MessageService messageService) {
        this.apiService = apiService;
        this.messageService = messageService;
    }
    
    @Override
    public DummyApiResponse callDummyApi() {
        return apiService.callDummyApi();
    }
    
    @Override
    public void sendMessage(String message) {
        messageService.sendMessage(message);
    }
}
