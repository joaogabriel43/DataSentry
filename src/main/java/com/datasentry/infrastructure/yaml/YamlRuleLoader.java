package com.datasentry.infrastructure.yaml;

import com.datasentry.domain.model.InvalidRuleDefinitionException;
import com.datasentry.domain.model.RuleType;
import com.datasentry.domain.model.ValidationRule;
import com.datasentry.domain.port.RuleLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class YamlRuleLoader implements RuleLoader {
    private static final Logger log = LoggerFactory.getLogger(YamlRuleLoader.class);
    private static final java.util.regex.Pattern IDENTIFIER_PATTERN = java.util.regex.Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]{0,63}$");

    private final String rulesPath;
    private final ResourceLoader resourceLoader;

    public YamlRuleLoader(
            @Value("${datasentry.rules.path:classpath:rules/datasentry-rules.yaml}") String rulesPath,
            ResourceLoader resourceLoader) {
        this.rulesPath = rulesPath;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public List<ValidationRule> loadRules() {
        log.info("Loading rules from {}", rulesPath);
        List<ValidationRule> rules = new ArrayList<>();
        Resource resource = resourceLoader.getResource(rulesPath);
        
        if (!resource.exists()) {
            log.warn("Rules file not found at {}. Returning empty list.", rulesPath);
            return rules;
        }

        try (InputStream inputStream = resource.getInputStream()) {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);
            
            if (data == null || !data.containsKey("rules")) {
                return rules;
            }

            List<Map<String, Object>> rulesList = (List<Map<String, Object>>) data.get("rules");
            if (rulesList == null) {
                return rules;
            }

            for (Map<String, Object> ruleMap : rulesList) {
                rules.add(parseRule(ruleMap));
            }
            
            log.info("Successfully loaded {} rules", rules.size());
        } catch (Exception e) {
            log.error("Failed to parse YAML rules file at {}", rulesPath, e);
            throw new RuntimeException("Failed to load validation rules", e);
        }

        return rules;
    }

    private ValidationRule parseRule(Map<String, Object> map) {
        String table = map.get("table") != null ? map.get("table").toString() : null;
        String column = map.get("column") != null ? map.get("column").toString() : null;
        
        if (table == null || !IDENTIFIER_PATTERN.matcher(table).matches()) {
            throw new InvalidRuleDefinitionException("Invalid table identifier: " + table);
        }
        if (column == null || !IDENTIFIER_PATTERN.matcher(column).matches()) {
            throw new InvalidRuleDefinitionException("Invalid column identifier: " + column);
        }
        
        String ruleTypeStr = map.get("ruleType") != null ? map.get("ruleType").toString() : null;
        String severityStr = map.getOrDefault("severity", "ERROR").toString();
        
        RuleType ruleType = RuleType.valueOf(ruleTypeStr.toUpperCase());
        
        Double min = null;
        if (map.containsKey("min")) {
            min = Double.valueOf(map.get("min").toString());
        }
        
        Double max = null;
        if (map.containsKey("max")) {
            max = Double.valueOf(map.get("max").toString());
        }
        
        String pattern = map.get("pattern") != null ? map.get("pattern").toString() : null;
        
        Double zScoreThreshold = 3.0;
        if (map.containsKey("zScoreThreshold")) {
            zScoreThreshold = Double.valueOf(map.get("zScoreThreshold").toString());
        }
        
        Integer windowDays = 30;
        if (map.containsKey("windowDays")) {
            windowDays = Integer.valueOf(map.get("windowDays").toString());
        }
        
        Long alertThreshold = null;
        if (map.containsKey("alertThreshold")) {
            alertThreshold = Long.valueOf(map.get("alertThreshold").toString());
        }
        
        String dateColumn = map.get("dateColumn") != null ? map.get("dateColumn").toString() : null;

        return new ValidationRule(table, column, ruleType, severityStr, min, max, pattern, zScoreThreshold, windowDays, alertThreshold, dateColumn);
    }
}
