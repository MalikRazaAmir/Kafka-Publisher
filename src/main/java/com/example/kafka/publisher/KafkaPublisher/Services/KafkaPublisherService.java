package com.example.kafka.publisher.KafkaPublisher.Services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;


import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;

@Service
public class KafkaPublisherService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaPublisherService.class);

    @Autowired
    private KafkaTemplate<String, CloudEvent> kafkaTemplate;

    public void publishMessage(String topic, String message) {
        publishMessage(topic, null, message);
    }

    public void publishMessage(String topic, String key, String message) {
        logger.info("Publishing message to topic: {} with key: {}", topic, key);
        CloudEvent cloudEvent;
        try{
            cloudEvent = toCloudEventJSON(message);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        CompletableFuture<SendResult<String, CloudEvent>> future = kafkaTemplate.send(topic, key, cloudEvent);

        future.whenComplete((result, exception) -> {
            if (exception == null) {
                logger.info("Message sent successfully to topic: {} with offset: {}",
                        topic, result.getRecordMetadata().offset());
            } else {
                logger.error("Failed to send message to topic: {} - Error: {}", topic, exception.getMessage());
            }
        });
    }

    private CloudEvent toCloudEventJSON(String message) throws JsonProcessingException {


        String eventId;
        String timeStr;

        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode jsonNode = (ObjectNode) objectMapper.readTree(message);

        JsonNode eventIdNode = jsonNode.get("id");
        String source = jsonNode.get("source").asText();
        String eventType = jsonNode.get("type").asText();
        String dataContentType = jsonNode.get("datacontenttype").asText();
        JsonNode jsonStrTime = jsonNode.get("time");
        ObjectNode dataNode = (ObjectNode) jsonNode.get("data");

        byte[] dataBytes = objectMapper.writeValueAsBytes(dataNode);

        if (jsonStrTime == null || jsonStrTime.isNull()) {
            timeStr = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } else {
            timeStr = jsonStrTime.asText();
        }

        if (eventIdNode == null || eventIdNode.isNull()) {
            eventId = UUID.randomUUID().toString();
        } else {
            eventId = eventIdNode.asText();
        }
        // Parse time to OffsetDateTime
        OffsetDateTime eventTime = OffsetDateTime.parse(timeStr, DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        return CloudEventBuilder.v1()
                .withId(eventId)
                .withSource(URI.create(source))
                .withType(eventType)
                .withDataContentType("application/json")
                .withData(dataBytes)
                .withTime(eventTime)
                .withDataContentType(dataContentType)
                .build();

    }
}
