package com.interswitch.bulktransaction;

import com.interswitch.bulktransaction.client.TransactionServiceClient;
import com.interswitch.bulktransaction.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionProcessorServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionServiceClient transactionServiceClient;

    @Autowired
    private JwtService jwtService;

    @Test
    void shouldTriggerFallbackAfterRetriesFail() throws Exception {
        when(transactionServiceClient.processTransaction(any()))
                .thenThrow(new RuntimeException("Simulated failure"));

        String token = jwtService.generateToken("user1", List.of("USER"));

        mockMvc.perform(post("/api/v1/bulk-transactions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                  "batchId": "BATCH-FAIL",
                  "transactions": [
                    { "transactionId": "TX_FAIL", "fromAccount": "123", "toAccount": "456", "amount": 100.00 }
                  ]
                }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].status").value("FAILED"))
                .andExpect(jsonPath("$.results[0].reason").value(org.hamcrest.Matchers.containsString("All retry attempts failed")));
    }
}
