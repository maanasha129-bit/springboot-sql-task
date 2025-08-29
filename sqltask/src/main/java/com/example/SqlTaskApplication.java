package com.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@SpringBootApplication
public class SqlTaskApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(SqlTaskApplication.class, args);
    }

    @Override
    public void run(String... args) {
        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate Webhook
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        Map<String, String> body = new HashMap<>();
        body.put("name", "Lithi Maanasha N");        // change with your details
        body.put("regNo", "22BEC0448");       // change with your RegNo
        body.put("email", "lithimaanasha.n2022@vitstudent.vit.ac.in");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.POST, request, Map.class);

        System.out.println("Webhook Response: " + response.getBody());

        // Extract webhook + token
        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        // Step 2: Prepare SQL Query
        String finalQuery = """
            SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME,
                   COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
            FROM EMPLOYEE e1
            JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
            LEFT JOIN EMPLOYEE e2 
              ON e1.DEPARTMENT = e2.DEPARTMENT
             AND e2.DOB > e1.DOB
            GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
            ORDER BY e1.EMP_ID DESC;
            """;

        // Step 3: Send SQL to webhook
        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", finalQuery);

        HttpHeaders answerHeaders = new HttpHeaders();
        answerHeaders.setContentType(MediaType.APPLICATION_JSON);
        answerHeaders.set("Authorization", accessToken);

        HttpEntity<Map<String, String>> answerRequest = new HttpEntity<>(answerBody, answerHeaders);

        ResponseEntity<String> answerResponse = restTemplate.exchange(
                webhookUrl, HttpMethod.POST, answerRequest, String.class);

        System.out.println("Submission Response: " + answerResponse.getBody());
    }
}
