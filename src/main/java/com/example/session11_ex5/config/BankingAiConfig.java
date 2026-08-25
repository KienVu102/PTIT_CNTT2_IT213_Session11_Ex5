package com.example.session11_ex5.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BankingAiProperties.class)
public class BankingAiConfig {
}
