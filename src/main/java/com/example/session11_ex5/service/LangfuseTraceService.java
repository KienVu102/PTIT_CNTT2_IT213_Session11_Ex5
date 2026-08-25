package com.example.session11_ex5.service;

import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.dto.LlmExtractionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class LangfuseTraceService {
    private static final Logger log = LoggerFactory.getLogger(LangfuseTraceService.class);

    public void recordTrace(String traceId,
                            BankingTransferRequest request,
                            LlmExtractionResponse llmResponse,
                            BigDecimal cost,
                            long latencyMs,
                            boolean failoverUsed) {
        log.info("LANGFUSE_TRACE traceId={} userId={} department={} modelUsed={} promptTokens={} completionTokens={} costUsd={} latencyMs={} failover={}",
                traceId,
                request.userId(),
                request.department(),
                llmResponse.modelUsed(),
                llmResponse.usage().promptTokens(),
                llmResponse.usage().completionTokens(),
                cost,
                latencyMs,
                failoverUsed);
    }
}
