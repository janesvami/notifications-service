package com.furniture.notificationservice.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.furniture.notificationservice.exception.NotificationException;
import com.furniture.notificationservice.service.iface.NotificationService;
import com.furniture.notificationservice.service.notification.NotificationRequest;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class NotificationKafkaListener {
    private final NotificationService notificationService;
    private final ObjectMapper mapper;

    public NotificationKafkaListener(
            NotificationService notificationService,
            @Qualifier("kafkaObjectMapper") ObjectMapper mapper
    ) {
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = {"notification"})
    public void processKafkaNotificationMessage(ConsumerRecord<String, String> record, Acknowledgment ack) {
        final var value = record.value();
        final var notificationRequest = getRequestFromMessageJson(value);
        notificationService.sendMessage(notificationRequest);
        ack.acknowledge();
    }

    private NotificationRequest getRequestFromMessageJson(String value) {
        try {
            return mapper.readValue(value, NotificationRequest.class);
        } catch (JsonProcessingException e) {
            throw new NotificationException(e.getMessage());
        }
    }
}