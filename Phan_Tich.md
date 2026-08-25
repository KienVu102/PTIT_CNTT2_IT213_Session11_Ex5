# Bài 5: Banking AI Agent khép kín có giám sát chi phí và tự phục hồi

## 1. Sơ đồ luồng ASCII

```text
Client
  |
  | POST /api/v1/banking/process
  v
MdcTraceFilter
  |-- Doc/Gan trace_id vao MDC
  |-- Tra ve header X-Trace-Id
  v
BankingAgentController
  |
  v
BankingAgentService
  |
  |-- Nap system prompt dong
  v
PromptRegistryService
  |
  v
Primary Cloud LLM - OpenRouter / gemini-2.5-flash
  |
  |-- Thanh cong
  |      |
  |      v
  |   TransactionDetails + token usage
  |
  |-- Loi 429 / 503 / Timeout
         |
         | Retry toi da 3 lan
         v
      Neu van loi
         |
         v
Local Ollama LLM - qwen2.5 hoac llama3
  |
  v
LlmCostCalculator
  |-- Tinh cost tu promptTokens + completionTokens + bang gia model
  v
LangfuseTraceService
  |-- Ghi traceId, userId, department, modelUsed, token usage, cost, latency, failover
  v
BankingApiResponse
  |-- transaction
  |-- traceId
  |-- latencyMs
  |-- cost
  |-- modelUsed
  v
Client
```

## 2. Thuyết minh kiến trúc

Hệ thống được chia theo các lớp rõ ràng:

- `controller`: nhận request REST tại `POST /api/v1/banking/process`.
- `filter`: `MdcTraceFilter` sinh hoặc nhận `X-Trace-Id`, gắn vào MDC với key `trace_id`.
- `dto`: định nghĩa `BankingTransferRequest`, `TransactionDetails`, `BankingApiResponse`, `TokenUsage`, `LlmExtractionResponse`.
- `service`: điều phối nghiệp vụ, lấy prompt, retry/failover, tính chi phí và ghi telemetry.
- `llm`: tách abstraction gọi LLM. `PrimaryCloudLlmClient` đại diện OpenRouter/gemini-2.5-flash, `LocalOllamaLlmClient` đại diện Ollama/qwen2.5.

Luồng chính ưu tiên Cloud LLM. Khi Cloud LLM phát sinh lỗi có thể phục hồi như HTTP 429, HTTP 503 hoặc timeout, service retry tối đa 3 lần. Nếu vẫn lỗi, service tự động chuyển sang Local Ollama để bóc tách giao dịch. Response vẫn giữ cùng format nên client không bị gián đoạn.

Trong môi trường bài tập chưa có API key OpenRouter và Ollama thật, hai LLM client dùng parser nội bộ để mô phỏng kết quả bóc tách ổn định. Thuộc tính `banking.ai.force-primary-failure=true` dùng để tái hiện kịch bản Cloud LLM lỗi và kiểm chứng failover.

## 3. DTO mẫu

Request:

```json
{
  "message": "Chuyen 500000 VND cho Nguyen Van B tai Vietcombank noi dung tra tien an",
  "userId": "USR_999",
  "department": "FINANCE"
}
```

TransactionDetails sau khi bóc tách:

```json
{
  "sender": "USR_999",
  "receiver": "Nguyen Van B",
  "bankCode": "VCB",
  "amount": 500000,
  "description": "tra tien an",
  "status": "SUCCESS"
}
```

## 4. Mã nguồn đã triển khai

- `src/main/java/com/example/session11_ex5/controller/BankingAgentController.java`
- `src/main/java/com/example/session11_ex5/service/BankingAgentService.java`
- `src/main/java/com/example/session11_ex5/service/PromptRegistryService.java`
- `src/main/java/com/example/session11_ex5/service/LlmCostCalculator.java`
- `src/main/java/com/example/session11_ex5/service/LangfuseTraceService.java`
- `src/main/java/com/example/session11_ex5/filter/MdcTraceFilter.java`
- `src/main/java/com/example/session11_ex5/llm/PrimaryCloudLlmClient.java`
- `src/main/java/com/example/session11_ex5/llm/LocalOllamaLlmClient.java`
- `src/main/java/com/example/session11_ex5/llm/RuleBasedTransferParser.java`
- `src/main/java/com/example/session11_ex5/dto/BankingTransferRequest.java`
- `src/main/java/com/example/session11_ex5/dto/TransactionDetails.java`
- `src/main/java/com/example/session11_ex5/dto/BankingApiResponse.java`
- `src/main/java/com/example/session11_ex5/dto/TokenUsage.java`
- `src/main/java/com/example/session11_ex5/dto/LlmExtractionResponse.java`

## 5. Minh chứng chạy thực tế

Lệnh kiểm thử:

```powershell
.\gradlew.bat test
```

Kết quả:

```text
BUILD SUCCESSFUL in 10s
4 actionable tasks: 4 executed
```

### Kịch bản 1: Cloud LLM thành công

Log được lấy từ `build/test-results/test/TEST-com.example.session11_ex5.BankingAgentServiceTests.xml`:

```text
2026-08-25 21:30:35.230 INFO  [trace-cloud-success-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_CALL attempt=1 model=gemini-2.5-flash
2026-08-25 21:30:35.231 INFO  [trace-cloud-success-demo] c.e.s.service.LangfuseTraceService - LANGFUSE_TRACE traceId=trace-cloud-success-demo userId=USR_999 department=FINANCE modelUsed=gemini-2.5-flash promptTokens=125 completionTokens=54 costUsd=0.00005115 latencyMs=0 failover=false
2026-08-25 21:30:35.231 INFO  [trace-cloud-success-demo] c.e.s.service.BankingAgentService - BANKING_AGENT_COMPLETED traceId=trace-cloud-success-demo modelUsed=gemini-2.5-flash costUsd=0.00005115 latencyMs=0 status=SUCCESS
```

### Kịch bản 2: Failover sang Local Ollama

Log được lấy từ `build/test-results/test/TEST-com.example.session11_ex5.BankingAgentFailoverTests.xml`:

```text
2026-08-25 21:30:34.826 INFO  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_CALL attempt=1 model=gemini-2.5-flash
2026-08-25 21:30:34.828 WARN  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_RETRYABLE_FAILURE attempt=1 maxRetries=3 reason=HTTP 503 Service Unavailable from OpenRouter, attempt=1
2026-08-25 21:30:34.828 INFO  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_CALL attempt=2 model=gemini-2.5-flash
2026-08-25 21:30:34.828 WARN  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_RETRYABLE_FAILURE attempt=2 maxRetries=3 reason=HTTP 503 Service Unavailable from OpenRouter, attempt=2
2026-08-25 21:30:34.829 INFO  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_CALL attempt=3 model=gemini-2.5-flash
2026-08-25 21:30:34.829 WARN  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_RETRYABLE_FAILURE attempt=3 maxRetries=3 reason=HTTP 503 Service Unavailable from OpenRouter, attempt=3
2026-08-25 21:30:34.829 WARN  [trace-failover-demo] c.e.s.service.BankingAgentService - PRIMARY_LLM_EXHAUSTED traceId=trace-failover-demo reason=HTTP 503 Service Unavailable from OpenRouter, attempt=3 action=FAILOVER_TO_LOCAL model=qwen2.5
2026-08-25 21:30:34.830 INFO  [trace-failover-demo] c.e.s.service.LangfuseTraceService - LANGFUSE_TRACE traceId=trace-failover-demo userId=USR_999 department=FINANCE modelUsed=qwen2.5 promptTokens=118 completionTokens=49 costUsd=0E-8 latencyMs=4 failover=true
2026-08-25 21:30:34.835 INFO  [trace-failover-demo] c.e.s.service.BankingAgentService - BANKING_AGENT_COMPLETED traceId=trace-failover-demo modelUsed=qwen2.5 costUsd=0E-8 latencyMs=4 status=SUCCESS
```

## 6. Cấu hình chính

```properties
banking.ai.primary-model=gemini-2.5-flash
banking.ai.local-model=qwen2.5
banking.ai.max-retries=3
banking.ai.force-primary-failure=false
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level [%X{trace_id}] %logger{36} - %msg%n
```

Khi cần kiểm thử failover:

```properties
banking.ai.force-primary-failure=true
```
