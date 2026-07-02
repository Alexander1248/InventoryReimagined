package ru.alexander1248.inventory_reimagined.conditions;

import ru.alexander1248.inventory_reimagined.configs.InventoryReimaginedModel;

import java.util.Map;

public final class StackRuleCompiler {
    private StackRuleCompiler() {
    }

    public static StackRule compile(String source) {
        int separatorIndex = source.indexOf("=>");
        if (separatorIndex < 0) {
            throw new ConditionException("Stack rule must contain '=>': " + source);
        }

        String conditionSource = source.substring(0, separatorIndex).trim();
        String operationSource = source.substring(separatorIndex + 2).trim();

        if (conditionSource.isEmpty()) {
            throw new ConditionException("Stack rule condition is empty: " + source);
        }

        String[] parts = operationSource.split("\\s+");
        if (parts.length != 2) {
            throw new ConditionException("Stack rule action must look like 'set 16', 'add 8' or 'multiply 2': " + source);
        }

        InventoryReimaginedModel.StackEditMode mode = parseMode(parts[0]);
        int value;

        try {
            value = Integer.parseInt(parts[1]);
        } catch (NumberFormatException exception) {
            throw new ConditionException("Stack rule value must be an integer: " + source, exception);
        }

        return new StackRule(ConditionCompiler.compile(conditionSource), mode, value, source);
    }

    private static InventoryReimaginedModel.StackEditMode parseMode(String source) {
        return switch (source.toLowerCase()) {
            case "set", "=" -> InventoryReimaginedModel.StackEditMode.SET;
            case "add", "+" -> InventoryReimaginedModel.StackEditMode.ADD;
            case "multiply", "mul", "*" -> InventoryReimaginedModel.StackEditMode.MULTIPLY;
            default -> throw new ConditionException("Unknown stack rule mode: " + source);
        };
    }

    public record StackRule(
            ConditionExpression condition,
            InventoryReimaginedModel.StackEditMode mode,
            int value,
            String source
    ) {
        public boolean matches(Map<String, ?> variables) {
            return condition.evaluateBoolean(variables);
        }
    }
}
