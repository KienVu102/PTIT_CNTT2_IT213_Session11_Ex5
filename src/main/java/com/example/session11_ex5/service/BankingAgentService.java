package com.example.session11_ex5.service;

import com.example.session11_ex5.config.BankingAiProperties;
import com.example.session11_ex5.dto.BankingApiResponse;
import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.dto.LlmExtractionResponse;
import com.example.session11_ex5.exception.RecoverableLlmException;
import com.example.session11_ex5.filter.MdcTraceFilter;
import com.example.session11_ex5.llm.LocalOllamaLlmClient;
import com.example.session11_ex5.llm.PrimaryCloudLlmClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BankingAgentService {
    private static final Logger log = LoggerFactory.getLogger(BankingAgentService.class);
    private static final String PROMPT_KEY = "banking.transfer.extractor";

    private final PromptRegistryService promptRegistryService;
    private final PrimaryCloudLlmClient primaryCloudLlmClient;
    private final LocalOllamaLlmClient localOllamaLlmClient;
    private final LlmCostCalculator costCalculator;
    private final LangfuseTraceService langfuseTraceService;
    private final BankingAiProperties properties;

    public BankingAgentService(PromptRegistryService promptRegistryService,
                               PrimaryCloudLlmClient primaryCloudLlmClient,
                               LocalOllamaLlmClient localOllamaLlmClient,
                               LlmCostCalculator costCalculator,
                               LangfuseTraceService langfuseTraceService,
                               BankingAiProperties properties) {
        this.promptRegistryService = promptRegistryService;
        this.primaryCloudLlmClient = primaryCloudLlmClient;
        this.localOllamaLlmClient = localOllamaLlmClient;
        this.costCalculator = costCalculator;
        this.langfuseTraceService = langfuseTraceService;
        this.properties = properties;
    }

    public BankingApiResponse process(BankingTransferRequest request) {
        long startedAt = System.nanoTime();
        String traceId = currentTraceId();
        String systemPrompt = promptRegistryService.getPrompt(PROMPT_KEY);

        boolean failoverUsed = false;
        LlmExtractionResponse llmResponse;
        try {
            llmResponse = callPrimaryWithRetry(systemPrompt, request);
        } catch (RecoverableLlmException ex) {
            failoverUsed = true;
            log.warn("PRIMARY_LLM_EXHAUSTED traceId={} reason={} action=FAILOVER_TO_LOCAL model={}",
                    traceId, ex.reason(), properties.getLocalModel());
            llmResponse = localOllamaLlmClient.extract(systemPrompt, request);
        }

        long latencyMs = (System.nanoTime() - startedAt) / 1_000_000;
        BigDecimal cost = costCalculator.calculate(llmResponse.modelUsed(), llmResponse.usage());
        langfuseTraceService.recordTrace(traceId, request, llmResponse, cost, latencyMs, failoverUsed);

        log.info("BANKING_AGENT_COMPLETED traceId={} modelUsed={} costUsd={} latencyMs={} status={}",
                traceId, llmResponse.modelUsed(), cost, latencyMs, llmResponse.transaction().status());
        return new BankingApiResponse(llmResponse.transaction(), traceId, latencyMs, cost, llmResponse.modelUsed());
    }

    private LlmExtractionResponse callPrimaryWithRetry(String systemPrompt, BankingTransferRequest request) {
        RecoverableLlmException lastException = null;
        for (int attempt = 1; attempt <= properties.getMaxRetries(); attempt++) {
            try {
                log.info("PRIMARY_LLM_CALL attempt={} model={}", attempt, properties.getPrimaryModel());
                return primaryCloudLlmClient.extract(systemPrompt, request);
            } catch (RecoverableLlmException ex) {
                lastException = ex;
                log.warn("PRIMARY_LLM_RETRYABLE_FAILURE attempt={} maxRetries={} reason={}",
                        attempt, properties.getMaxRetries(), ex.reason());
            }
        }
        throw lastException == null ? new RecoverableLlmException("Primary LLM exhausted") : lastException;
    }

    private String currentTraceId() {
        String traceId = MDC.get(MdcTraceFilter.TRACE_ID);
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();
            MDC.put(MdcTraceFilter.TRACE_ID, traceId);
        }
        return traceId;
    }
}
