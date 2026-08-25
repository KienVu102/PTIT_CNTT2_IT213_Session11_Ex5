package com.example.session11_ex5;

import com.example.session11_ex5.dto.BankingApiResponse;
import com.example.session11_ex5.filter.MdcTraceFilter;
import com.example.session11_ex5.service.BankingAgentService;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = "banking.ai.force-primary-failure=true")
class BankingAgentFailoverTests {
    @Autowired
    private BankingAgentService bankingAgentService;

    @Test
    void failoverToLocalOllamaAfterRetries() {
        MDC.put(MdcTraceFilter.TRACE_ID, "trace-failover-demo");
        BankingApiResponse response = bankingAgentService.process(BankingAgentServiceTests.sampleRequest());

        assertThat(response.modelUsed()).isEqualTo("qwen2.5");
        assertThat(response.transaction().status()).isEqualTo("SUCCESS");
        assertThat(response.cost()).isEqualByComparingTo("0.00000000");
        MDC.clear();
    }
}
