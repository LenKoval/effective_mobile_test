package com.example.bankcards.controller.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;

@TestConfiguration
@ComponentScan({"com.example.bankcards.config", "com.example.bankcards.security"})
public class ControllersConfig {
}
