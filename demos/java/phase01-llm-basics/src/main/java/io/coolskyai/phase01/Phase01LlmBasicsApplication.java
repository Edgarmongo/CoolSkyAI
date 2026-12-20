package io.coolskyai.phase01;

import io.coolskyai.phase01.config.LlmBasicsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LlmBasicsProperties.class)
public class Phase01LlmBasicsApplication {

    public static void main(String[] args) {
        SpringApplication.run(Phase01LlmBasicsApplication.class, args);
    }
}
