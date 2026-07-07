package com.yule.pojo;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "ai.nlp")
public class AiNlpProperties {

    private Map<String, List<String>> intentKeywords;

    private Map<String, List<String>> entityPrefixes;

    private List<String> invalidNames;

    private List<String> queryMessageKeywords;

    private String nameSuffix = "的";
}
