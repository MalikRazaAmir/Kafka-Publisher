package com.example.kafka.publisher.KafkaPublisher.Services;

import com.example.kafka.publisher.KafkaPublisher.Utils.JsonFileReaderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class FileToKafkaService {

    private static final Logger logger = LoggerFactory.getLogger(FileToKafkaService.class);

    @Autowired
    private JsonFileReaderService jsonFileReaderService;

    @Autowired
    private KafkaPublisherService kafkaPublisherService;

    public void processFileAndPublish(String filePath, String kafkaTopic) throws IOException {
        processFileAndPublish(filePath, kafkaTopic, null);
    }

    public void processFileAndPublish(String filePath, String kafkaTopic, String messageKey) throws IOException {
        logger.info("Processing file: {} for topic: {}", filePath, kafkaTopic);

        // Read JSON from file
        String jsonContent = jsonFileReaderService.readJsonFromFile(filePath);

        // Validate JSON
        if (!jsonFileReaderService.isValidJson(jsonContent)) {
            throw new IllegalArgumentException("Invalid JSON format in file: " + filePath);
        }

        // Publish to Kafka
        kafkaPublisherService.publishMessage(kafkaTopic, messageKey, jsonContent);

        logger.info("Successfully processed and published file: {} to topic: {}", filePath, kafkaTopic);
    }
}
