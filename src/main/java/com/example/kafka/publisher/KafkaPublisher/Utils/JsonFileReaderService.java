package com.example.kafka.publisher.KafkaPublisher.Utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Service
public class JsonFileReaderService {

    private static final Logger logger = LoggerFactory.getLogger(JsonFileReaderService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String readJsonFromFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            throw new IOException("File not found: " + filePath);
        }

        logger.info("Reading JSON file from: {}", filePath);
        return Files.readString(path);
    }

    public JsonNode parseJsonString(String jsonString) throws IOException {
        return objectMapper.readTree(jsonString);
    }

    public boolean isValidJson(String jsonString) {
        try {
            objectMapper.readTree(jsonString);
            return true;
        } catch (IOException e) {
            logger.error("Invalid JSON format: {}", e.getMessage());
            return false;
        }
    }
}
