package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);
    
    private final JmsTemplate jmsTemplate;
    
    @Value("${mq.topic.name}")
    private String topicName;
    
    public MessageService(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }
    
    public void sendMessage(String message) {
        logger.info("Sending message to topic {}: {}", topicName, message);
        jmsTemplate.convertAndSend(topicName, message);
        logger.info("Message sent successfully to topic: {}", topicName);
    }
}
