package com.example.session11_ex5;

import com.example.session11_ex5.dto.BankingApiResponse;
import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.filter.MdcTraceFilter;
import com.example.session11_ex5.service.BankingAgentService;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BankingAgentServiceTests {
    @Autowired
    private BankingAgentService bankingAgentService;

    @Test
    void cloudLlmSuccess() {
        MDC.put(MdcTraceFilter.TRACE_ID, "trace-cloud-success-demo");
        BankingApiResponse response = bankingAgentService.process(sampleRequest());

        assertThat(response.modelUsed()).isEqualTo("gemini-2.5-flash");
        assertThat(response.transaction().receiver()).isEqualTo("Nguyen Van B");
        assertThat(response.transaction().bankCode()).isEqualTo("VCB");
        assertThat(response.transaction().amount()).isEqualTo(500000);
        MDC.clear();
    }

    static BankingTransferRequest sampleRequest() {
        return new BankingTransferRequest(
                "Chuyen 500000 VND cho Nguyen Van B tai Vietcombank noi dung tra tien an",
                "USR_999",
                "FINANCE"
        );
    }
}
