package com.datasentry.domain.model;

public class InvalidRuleDefinitionException extends RuntimeException {
    public InvalidRuleDefinitionException(String message) {
        super(message);
    }
}
