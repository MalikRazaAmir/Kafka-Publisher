package com.example.kafka.publisher.KafkaPublisher;

import com.example.kafka.publisher.KafkaPublisher.GUI.KafkaPublisherGUI;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;

@SpringBootApplication
public class KafkaPublisherApplication {

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			// Fall back to default
		}

		// Set GUI mode
		System.setProperty("java.awt.headless", "false");

		// Start Spring Boot context
		SpringApplication app = new SpringApplication(KafkaPublisherApplication.class);
		app.setHeadless(false);
		ConfigurableApplicationContext context = app.run(args);

		// Initialize GUI
		SwingUtilities.invokeLater(() -> {
			KafkaPublisherGUI gui = context.getBean(KafkaPublisherGUI.class);
			gui.initializeGUI();
		});

	}

}
