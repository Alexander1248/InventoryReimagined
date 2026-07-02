package ru.alexander1248.inventory_reimagined.conditions;

import java.util.Map;

public interface ConditionExpression {
    Object evaluate(Map<String, ?> variables);

    default boolean evaluateBoolean(Map<String, ?> variables) {
        return ConditionValues.asBoolean(evaluate(variables));
    }
}
