package com.bajaj.qualifier.service;

import com.bajaj.qualifier.dto.SolutionSubmission;
import com.bajaj.qualifier.dto.WebhookRequest;
import com.bajaj.qualifier.dto.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    private final RestTemplate restTemplate;

    @Value("${api.base.url}")
    private String baseUrl;

    @Value("${student.name}")
    private String studentName;

    @Value("${student.regNo}")
    private String studentRegNo;

    @Value("${student.email}")
    private String studentEmail;

    @Value("${api.retry.max-attempts}")
    private int maxRetryAttempts;

    @Value("${api.retry.initial-delay}")
    private long initialDelay;

    @Value("${api.retry.multiplier}")
    private int delayMultiplier;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void executeWorkflow() {
        try {
            logger.info("Starting Bajaj Qualifier workflow...");
            
            // Step 1: Generate Webhook
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse == null || webhookResponse.getWebhook() == null || webhookResponse.getAccessToken() == null) {
                logger.error("Failed to generate webhook. Aborting workflow.");
                return;
            }
            
            logger.info("Webhook generated successfully");
            logger.info("Webhook URL: {}", webhookResponse.getWebhook());
            
            // Step 2: Prepare SQL Solution
            String sqlQuery = getSqlSolution();
            logger.info("SQL Solution prepared");
            
            // Step 3: Submit Solution with Retry Logic
            submitSolutionWithRetry(webhookResponse.getWebhook(), webhookResponse.getAccessToken(), sqlQuery);
            
            logger.info("Workflow completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error during workflow execution: {}", e.getMessage(), e);
        }
    }

    private WebhookResponse generateWebhook() {
        try {
            String url = baseUrl + "/hiring/generateWebhook/JAVA";
            
            WebhookRequest request = new WebhookRequest(studentName, studentRegNo, studentEmail);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Sending webhook generation request to: {}", url);
            logger.info("Request payload: {}", request);
            
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(url, entity, WebhookResponse.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                logger.info("Webhook generation successful");
                return response.getBody();
            } else {
                logger.error("Webhook generation failed with status: {}", response.getStatusCode());
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Error generating webhook: {}", e.getMessage(), e);
            return null;
        }
    }

    private String getSqlSolution() {
        // SQL Solution for ODD Question
        return "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
               "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME " +
               "FROM PAYMENTS p " +
               "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
               "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
               "WHERE DAY(p.PAYMENT_TIME) != 1 " +
               "ORDER BY p.AMOUNT DESC " +
               "LIMIT 1";
    }

    private void submitSolutionWithRetry(String webhookUrl, String accessToken, String sqlQuery) {
        int attempt = 0;
        long delay = initialDelay;
        
        while (attempt < maxRetryAttempts) {
            attempt++;
            
            try {
                logger.info("Submission attempt {}/{}", attempt, maxRetryAttempts);
                
                boolean success = submitSolution(webhookUrl, accessToken, sqlQuery);
                
                if (success) {
                    logger.info("Solution submitted successfully on attempt {}", attempt);
                    return;
                }
                
                if (attempt < maxRetryAttempts) {
                    logger.warn("Submission failed. Retrying in {} ms...", delay);
                    Thread.sleep(delay);
                    delay *= delayMultiplier;
                }
                
            } catch (InterruptedException e) {
                logger.error("Retry interrupted: {}", e.getMessage());
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                logger.error("Error during submission attempt {}: {}", attempt, e.getMessage());
                
                if (attempt < maxRetryAttempts) {
                    try {
                        logger.warn("Retrying in {} ms...", delay);
                        Thread.sleep(delay);
                        delay *= delayMultiplier;
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
        
        logger.error("Failed to submit solution after {} attempts", maxRetryAttempts);
    }

    private boolean submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        try {
            SolutionSubmission submission = new SolutionSubmission(sqlQuery);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SolutionSubmission> entity = new HttpEntity<>(submission, headers);
            
            logger.info("Submitting solution to: {}", webhookUrl);
            logger.info("SQL Query: {}", sqlQuery);
            
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Submission successful. Response: {}", response.getBody());
                return true;
            } else {
                logger.error("Submission failed with status: {}", response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error submitting solution: {}", e.getMessage());
            return false;
        }
    }
}
