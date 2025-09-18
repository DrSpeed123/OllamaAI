package com.example.ollamaAI;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("application.yaml")
@EnableAspectJAutoProxy
public class Config {
}
