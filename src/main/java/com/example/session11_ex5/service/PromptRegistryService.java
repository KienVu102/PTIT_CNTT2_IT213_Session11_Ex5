package com.example.session11_ex5.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PromptRegistryService {
    private final Map<String, String> prompts = Map.of(
            "banking.transfer.extractor",
            """
            Ban la Banking AI Agent. Hay boc tach yeu cau chuyen khoan tieng Viet thanh JSON.
            Chi tra ve cac truong: sender, receiver, bankCode, amount, description, status.
            bankCode phai dung ma ngan hang ngan gon, vi du Vietcombank la VCB.
            status mac dinh la SUCCESS khi du thong tin.
            """
    );

    public String getPrompt(String promptKey) {
        String prompt = prompts.get(promptKey);
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt key not found: " + promptKey);
        }
        return prompt;
    }
}
