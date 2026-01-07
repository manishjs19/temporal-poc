package com.example.demo.temporal.activity;

import com.example.demo.model.DummyApiResponse;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface DemoActivities {
    
    @ActivityMethod
    DummyApiResponse callDummyApi();
    
    @ActivityMethod
    void sendMessage(String message);
}
