package com.substring.quizes.quiz_service.Controllers;

import org.springframework.aot.hint.annotation.Reflective;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RefreshScope
@RequestMapping("/api/v1/config")
public class ConfigTestController {

    @Value("${config.value}")
String configValue;

    @GetMapping
    public String test() {
        System.out.println(configValue);
        return configValue;
    }
}
