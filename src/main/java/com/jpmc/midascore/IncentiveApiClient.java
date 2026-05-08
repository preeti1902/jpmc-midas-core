package com.jpmc.midascore;

import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class IncentiveApiClient {

    private final RestTemplate restTemplate;
    private static final String INCENTIVE_URL = "http://localhost:8080/incentive";

    public IncentiveApiClient() {
        this.restTemplate = new RestTemplate();
    }

    public float getIncentive(Transaction transaction) {
        try {
            Incentive incentive = restTemplate.postForObject(
                    INCENTIVE_URL,      // where to send the request
                    transaction,        // what to send (Spring converts to JSON)
                    Incentive.class     // what to expect back (Spring converts from JSON)
            );
            if (incentive != null) {
                return incentive.getAmount();
            }
        } catch (Exception e) {
            System.out.println("Incentive API error: " + e.getMessage());
        }
        return 0f;  // if anything fails, incentive = 0, transaction still processes
    }
}

