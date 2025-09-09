package com.example.kafka.publisher.KafkaPublisher.GUI;

import com.example.kafka.publisher.KafkaPublisher.Services.KafkaPublisherService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class KafkaPublisherGUI extends JFrame{
    @Autowired
    private KafkaPublisherService kafkaPublisherService;

    private JTextArea jsonTextArea;
    private JTextField topicField;
    private JTextField messageKeyField;
    private JTextArea logTextArea;
    private JButton publishButton;
    private JButton clearButton;
    private JButton loadFileButton;
    private JButton validateJsonButton;
    private JLabel statusLabel;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void initializeGUI() {
        setTitle("Kafka Publisher - JSON Message Publisher");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Set application icon
        try {
            setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/kafka-icon.png")));
        } catch (Exception e) {
            // Ignore if icon not found
        }

        createComponents();
        layoutComponents();
        addEventListeners();

        setSize(900, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void createComponents() {
        // JSON Input Area
        jsonTextArea = new JTextArea(15, 50);
        jsonTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        jsonTextArea.setText("""
    {
      "id": "4446acad-efd2-49e7-af9b-0f6b6369f479",
      "data": {
        "message": "Hello"
      },
      "time": "2025-05-05T15:18:21.8580742+05:00",
      "type": "it.infocert.components.docconv.domain.event.ConversionDoneEvent",
      "source": "urn:ic:shcom:shcompts:docconvsrv",
      "subject": "ConversionDoneEvent",
      "specversion": "1.0",
      "correlationid": "7ddb961d-4651-4357-b4ae-f4c509a1fbb4",
      "datacontenttype": "application/json"
    }
    """);
        jsonTextArea.setLineWrap(true);
        jsonTextArea.setWrapStyleWord(true);

        // Topic and Key Fields
        topicField = new JTextField("my-topic", 20);
        messageKeyField = new JTextField(20);
        messageKeyField.setToolTipText("Optional: Leave empty for null key");

        // Buttons
        publishButton = new JButton("Publish to Kafka");
        publishButton.setBackground(new Color(34, 139, 34));
        publishButton.setForeground(Color.BLACK);
        publishButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        clearButton = new JButton("Clear");
        loadFileButton = new JButton("Load from File");
        validateJsonButton = new JButton("Validate JSON");

        // Log Area
        logTextArea = new JTextArea(8, 50);
        logTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        logTextArea.setEditable(false);
        logTextArea.setBackground(new Color(248, 248, 248));

        // Status Label
        statusLabel = new JLabel("Ready to publish messages");
        statusLabel.setForeground(new Color(34, 139, 34));
    }

    private void layoutComponents() {
        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top panel - Topic and Key
        JPanel topPanel = createTopPanel();

        // Center panel - JSON input
        JPanel centerPanel = createCenterPanel();

        // Bottom panel - Buttons and logs
        JPanel bottomPanel = createBottomPanel();

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(new TitledBorder("Kafka Configuration"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Topic
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        topPanel.add(new JLabel("Topic Name*:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        topPanel.add(topicField, gbc);

        // Message Key
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        topPanel.add(new JLabel("Message Key:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        topPanel.add(messageKeyField, gbc);

        return topPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(new TitledBorder("JSON Message Content"));

        JScrollPane jsonScrollPane = new JScrollPane(jsonTextArea);
        jsonScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // JSON buttons panel
        JPanel jsonButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        jsonButtonPanel.add(loadFileButton);
        jsonButtonPanel.add(validateJsonButton);
        jsonButtonPanel.add(clearButton);

        centerPanel.add(jsonButtonPanel, BorderLayout.NORTH);
        centerPanel.add(jsonScrollPane, BorderLayout.CENTER);

        return centerPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Publish button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(publishButton);

        // Log panel
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(new TitledBorder("Activity Log"));

        JScrollPane logScrollPane = new JScrollPane(logTextArea);
        logScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        logPanel.add(logScrollPane, BorderLayout.CENTER);

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(logPanel, BorderLayout.CENTER);

        return bottomPanel;
    }

    private void addEventListeners() {
        publishButton.addActionListener(new PublishActionListener());
        clearButton.addActionListener(e -> clearFields());
        loadFileButton.addActionListener(new LoadFileActionListener());
        validateJsonButton.addActionListener(new ValidateJsonActionListener());

        // Enter key for publishing
        KeyStroke enterKey = KeyStroke.getKeyStroke("ctrl ENTER");
        publishButton.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(enterKey, "publish");
        publishButton.getActionMap().put("publish", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                publishMessage();
            }
        });
    }

    private class PublishActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            publishMessage();
        }
    }

    private class LoadFileActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            loadJsonFromFile();
        }
    }

    private class ValidateJsonActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            validateJson();
        }
    }

    private void publishMessage() {
        String topic = topicField.getText().trim();
        String messageKey = messageKeyField.getText().trim();
        String jsonContent = jsonTextArea.getText().trim();

        // Validation
        if (topic.isEmpty()) {
            showError("Topic name is required!");
            topicField.requestFocus();
            return;
        }

        if (jsonContent.isEmpty()) {
            showError("JSON content is required!");
            jsonTextArea.requestFocus();
            return;
        }

        if (!isValidJson(jsonContent)) {
            showError("Invalid JSON format! Please check your JSON syntax.");
            return;
        }

        // Disable button during publishing
        publishButton.setEnabled(false);
        publishButton.setText("Publishing...");
        statusLabel.setText("Publishing message...");
        statusLabel.setForeground(Color.ORANGE);

        // Publish in background thread
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    String key = messageKey.isEmpty() ? null : messageKey;
                    kafkaPublisherService.publishMessage(topic, key, jsonContent);
                    return null;
                } catch (Exception e) {
                    throw e;
                }
            }

            @Override
            protected void done() {
                publishButton.setEnabled(true);
                publishButton.setText("Publish to Kafka");

                try {
                    get(); // Check for exceptions
                    logSuccess("Message published successfully to topic: " + topic);
                    statusLabel.setText("Message published successfully!");
                    statusLabel.setForeground(new Color(34, 139, 34));
                } catch (Exception e) {
                    logError("Failed to publish message: " + e.getMessage());
                    statusLabel.setText("Failed to publish message");
                    statusLabel.setForeground(Color.RED);
                }
            }
        };

        worker.execute();
    }

    private void loadJsonFromFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("JSON files", "json"));
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                String content = Files.readString(selectedFile.toPath());
                jsonTextArea.setText(content);
                logInfo("Loaded JSON from file: " + selectedFile.getName());
                statusLabel.setText("File loaded successfully");
                statusLabel.setForeground(new Color(34, 139, 34));
            } catch (IOException e) {
                showError("Failed to read file: " + e.getMessage());
                logError("Failed to load file: " + e.getMessage());
            }
        }
    }

    private void validateJson() {
        String jsonContent = jsonTextArea.getText().trim();
        if (jsonContent.isEmpty()) {
            showWarning("No JSON content to validate");
            return;
        }

        if (isValidJson(jsonContent)) {
            showInfo("JSON is valid!");
            logInfo("JSON validation passed");
            statusLabel.setText("JSON is valid");
            statusLabel.setForeground(new Color(34, 139, 34));
        } else {
            showError("Invalid JSON format!");
            statusLabel.setText("Invalid JSON format");
            statusLabel.setForeground(Color.RED);
        }
    }

    private boolean isValidJson(String jsonString) {
        try {
            objectMapper.readTree(jsonString);
            return true;
        } catch (Exception e) {
            logError("JSON validation error: " + e.getMessage());
            return false;
        }
    }

    private void clearFields() {
        jsonTextArea.setText("");
        messageKeyField.setText("");
        logTextArea.setText("");
        statusLabel.setText("Fields cleared");
        statusLabel.setForeground(new Color(34, 139, 34));
        jsonTextArea.requestFocus();
    }

    private void logInfo(String message) {
        appendLog("[INFO] " + getCurrentTimestamp() + " - " + message);
    }

    private void logSuccess(String message) {
        appendLog("[SUCCESS] " + getCurrentTimestamp() + " - " + message);
    }

    private void logError(String message) {
        appendLog("[ERROR] " + getCurrentTimestamp() + " - " + message);
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logTextArea.append(message + "\n");
            logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
        });
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
