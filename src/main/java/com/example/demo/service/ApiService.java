package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.model.DummyApiResponse;

@Service
public class ApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(ApiService.class);
    
    private final RestTemplate restTemplate;
    
    @Value("${api.dummy.url}")
    private String dummyApiUrl;
    
    public ApiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public DummyApiResponse callDummyApi() {
        logger.info("Calling dummy API: {}", dummyApiUrl);
        DummyApiResponse response = restTemplate.getForObject(dummyApiUrl, DummyApiResponse.class);
        logger.info("Received response from dummy API: {}", response);
        return response;
    }
}
