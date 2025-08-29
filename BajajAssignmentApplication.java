package com.bajaj.assignment;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@SpringBootApplication
public class BajajAssignmentApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BajajAssignmentApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // STEP 1: Generate webhook
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> generateBody = Map.of(
            "name", "Y.Surya",
            "regNo", "22BCE20272",
            "email", "surya.22bce20272@vitapstudent.ac.in"
        );

        ResponseEntity<Map> generateResponse =
                restTemplate.postForEntity(generateUrl, generateBody, Map.class);

        Map<String, Object> responseBody = generateResponse.getBody();
        String webhookUrl = (String) responseBody.get("webhookUrl");
        String accessToken = (String) responseBody.get("accessToken");

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        // STEP 2: Your final SQL query
        String finalSqlQuery =
            "SELECT p.AMOUNT AS SALARY, " +
            "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
            "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
            "d.DEPARTMENT_NAME " +
            "FROM PAYMENTS p " +
            "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
            "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
            "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
            "ORDER BY p.AMOUNT DESC " +
            "LIMIT 1;";

        // STEP 3: Submit SQL to webhook
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        Map<String, String> submissionBody = Map.of("finalQuery", finalSqlQuery);
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(submissionBody, headers);

        ResponseEntity<String> submitResponse =
                restTemplate.postForEntity(webhookUrl, requestEntity, String.class);

        System.out.println("Submission Response: " + submitResponse.getBody());
    }
}
