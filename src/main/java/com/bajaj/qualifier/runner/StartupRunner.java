package com.bajaj.qualifier.runner;

import com.bajaj.qualifier.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(StartupRunner.class);

    private final WebhookService webhookService;

    public StartupRunner(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @Override
    public void run(ApplicationArguments args) {
        logger.info("=".repeat(80));
        logger.info("Application started - Executing Bajaj Qualifier workflow");
        logger.info("=".repeat(80));
        
        webhookService.executeWorkflow();
        
        logger.info("=".repeat(80));
        logger.info("Workflow execution completed");
        logger.info("=".repeat(80));
    }
}
