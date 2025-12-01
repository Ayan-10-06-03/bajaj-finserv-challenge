package com.bajajfinserv.service;

import com.bajajfinserv.model.SolutionRequest;
import com.bajajfinserv.model.WebhookRequest;
import com.bajajfinserv.model.WebhookResponse;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {
    
    private static final String GENERATE_WEBHOOK_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    
    private static final String SUBMIT_WEBHOOK_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
    
    // ⚠️⚠️⚠️ CHANGE THESE TO YOUR DETAILS! ⚠️⚠️⚠️
    private static final String YOUR_NAME = "Aditya Ayan Singh";
    private static final String YOUR_REG_NO = "22BCE3372"; // Must be EVEN number
    private static final String YOUR_EMAIL = "adityaayan.singh2022@vitstudent.ac.in";
    
    private static final String SQL_SOLUTION = 
        "SELECT d.DEPARTMENT_NAME, " +
        "ROUND(AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())), 2) AS AVERAGE_AGE, " +
        "GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) ORDER BY e.EMP_ID SEPARATOR ', ') AS EMPLOYEE_LIST " +
        "FROM DEPARTMENT d " +
        "INNER JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
        "INNER JOIN (SELECT EMP_ID FROM PAYMENTS WHERE AMOUNT > 70000 GROUP BY EMP_ID) p ON e.EMP_ID = p.EMP_ID " +
        "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
        "ORDER BY d.DEPARTMENT_ID DESC";
    
    private final RestTemplate restTemplate;
    
    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }
    
    @EventListener(ApplicationReadyEvent.class)
    public void executeChallenge() {
        try {
            System.out.println("============================================================");
            System.out.println("Starting Bajaj Finserv Health Challenge...");
            System.out.println("============================================================");
            
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse == null || webhookResponse.getWebhook() == null) {
                System.err.println("Failed to generate webhook!");
                return;
            }
            
            System.out.println("\nWebhook generated successfully!");
            System.out.println("Webhook URL: " + webhookResponse.getWebhook());
            System.out.println("Access Token: " + webhookResponse.getAccessToken());
            
            boolean success = submitSolution(
                webhookResponse.getWebhook(), 
                webhookResponse.getAccessToken()
            );
            
            if (success) {
                System.out.println("\n============================================================");
                System.out.println("SUCCESS! Solution submitted successfully!");
                System.out.println("============================================================");
            } else {
                System.err.println("\nFailed to submit solution!");
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private WebhookResponse generateWebhook() {
        try {
            WebhookRequest request = new WebhookRequest(YOUR_NAME, YOUR_REG_NO, YOUR_EMAIL);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            System.out.println("\nGenerating webhook...");
            
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                GENERATE_WEBHOOK_URL,
                entity,
                WebhookResponse.class
            );
            
            return response.getBody();
            
        } catch (Exception e) {
            System.err.println("Error generating webhook: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private boolean submitSolution(String webhookUrl, String accessToken) {
        try {
            SolutionRequest request = new SolutionRequest(SQL_SOLUTION);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);
            
            System.out.println("\nSubmitting solution...");
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                SUBMIT_WEBHOOK_URL,
                entity,
                String.class
            );
            
            System.out.println("Response: " + response.getBody());
            
            return response.getStatusCode().is2xxSuccessful();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}