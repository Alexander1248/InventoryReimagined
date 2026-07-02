package ru.alexander1248.inventory_reimagined.conditions;

public class ConditionException extends RuntimeException {
    public ConditionException(String message) {
        super(message);
    }

    public ConditionException(String message, Throwable cause) {
        super(message, cause);
    }
}
