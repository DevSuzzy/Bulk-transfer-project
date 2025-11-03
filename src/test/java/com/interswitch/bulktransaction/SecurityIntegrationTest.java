package com.interswitch.bulktransaction;

import com.interswitch.bulktransaction.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void userRoleCanSubmitTransactions() throws Exception {
        String token = jwtService.generateToken("user1", List.of("USER"));

        mockMvc.perform(post("/api/v1/bulk-transactions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                  "batchId": "BATCH-SECURE",
                  "transactions": [
                    { "transactionId": "TX001", "fromAccount": "123", "toAccount": "456", "amount": 100.00 }
                  ]
                }
                """))
                .andExpect(status().isOk());
    }

    @Test
    void adminRoleCanViewBatchResults() throws Exception {
        String token = jwtService.generateToken("admin1", List.of("ADMIN"));

        mockMvc.perform(get("/api/v1/bulk-transactions/BATCH-SECURE")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedAccessShouldBeForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/bulk-transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
    }
}
