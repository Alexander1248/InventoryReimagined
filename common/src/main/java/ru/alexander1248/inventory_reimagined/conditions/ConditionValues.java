package ru.alexander1248.inventory_reimagined.conditions;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

final class ConditionValues {
    private ConditionValues() {
    }

    static boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.doubleValue() != 0.0d;
        }
        if (value instanceof String string) {
            return !string.isEmpty();
        }
        return value != null;
    }

    static double asNumber(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof Boolean bool) {
            return bool ? 1.0d : 0.0d;
        }
        if (value instanceof String string) {
            try {
                return Double.parseDouble(string);
            } catch (NumberFormatException exception) {
                throw new ConditionException("Value '" + string + "' is not numeric", exception);
            }
        }
        throw new ConditionException("Value '" + value + "' is not numeric");
    }

    static int compare(Object left, Object right) {
        if (left == null || right == null) {
            throw new ConditionException("Cannot compare null values");
        }
        if (left instanceof Number || right instanceof Number || left instanceof Boolean || right instanceof Boolean) {
            return Double.compare(asNumber(left), asNumber(right));
        }
        if (left instanceof String leftString && right instanceof String rightString) {
            return leftString.compareTo(rightString);
        }
        if (left instanceof Comparable<?> && left.getClass().isInstance(right)) {
            @SuppressWarnings("unchecked")
            Comparable<Object> comparable = (Comparable<Object>) left;
            return comparable.compareTo(right);
        }
        throw new ConditionException("Cannot compare values of types " + left.getClass().getName() + " and " + right.getClass().getName());
    }

    static Object add(Object left, Object right) {
        if (left instanceof String || right instanceof String) {
            return String.valueOf(left) + right;
        }
        return asNumber(left) + asNumber(right);
    }

    static Object subtract(Object left, Object right) {
        return asNumber(left) - asNumber(right);
    }

    static Object multiply(Object left, Object right) {
        return asNumber(left) * asNumber(right);
    }

    static Object divide(Object left, Object right) {
        return asNumber(left) / asNumber(right);
    }

    static Object modulo(Object left, Object right) {
        return asNumber(left) % asNumber(right);
    }

    static Object negate(Object value) {
        return -asNumber(value);
    }

    static boolean equalsValue(Object left, Object right) {
        if (containsCompatible(left)) {
            return containsValue(left, right);
        }
        if (containsCompatible(right)) {
            return containsValue(right, left);
        }
        if ((left instanceof Number || left instanceof Boolean || left instanceof String)
                && (right instanceof Number || right instanceof Boolean || right instanceof String)) {
            if ((left instanceof String) || (right instanceof String)) {
                return Objects.equals(String.valueOf(left), String.valueOf(right));
            }
            return Double.compare(asNumber(left), asNumber(right)) == 0;
        }
        return Objects.equals(left, right);
    }

    static boolean containsValue(Object container, Object value) {
        if (container == null) {
            return false;
        }
        if (!(value instanceof String) && containsCompatible(value)) {
            for (Object candidate : iterateElements(value)) {
                if (containsValue(container, candidate)) {
                    return true;
                }
            }
            return false;
        }
        if (container instanceof String string) {
            return string.contains(String.valueOf(value));
        }
        if (container instanceof Collection<?> collection) {
            for (Object entry : collection) {
                if (equalsScalar(entry, value)) {
                    return true;
                }
            }
            return false;
        }
        if (container instanceof Iterable<?> iterable) {
            for (Object entry : iterable) {
                if (equalsScalar(entry, value)) {
                    return true;
                }
            }
            return false;
        }
        if (container instanceof Map<?, ?> map) {
            return map.containsKey(value) || map.containsValue(value);
        }
        if (container.getClass().isArray()) {
            int length = Array.getLength(container);
            for (int index = 0; index < length; index++) {
                if (equalsScalar(Array.get(container, index), value)) {
                    return true;
                }
            }
            return false;
        }
        throw new ConditionException("Value of type " + container.getClass().getName() + " does not support 'contains'");
    }

    private static boolean containsCompatible(Object value) {
        return value instanceof String
                || value instanceof Collection<?>
                || value instanceof Iterable<?>
                || value instanceof Map<?, ?>
                || (value != null && value.getClass().isArray());
    }

    private static boolean equalsScalar(Object left, Object right) {
        if ((left instanceof Number || left instanceof Boolean || left instanceof String)
                && (right instanceof Number || right instanceof Boolean || right instanceof String)) {
            if ((left instanceof String) || (right instanceof String)) {
                return Objects.equals(String.valueOf(left), String.valueOf(right));
            }
            return Double.compare(asNumber(left), asNumber(right)) == 0;
        }
        return Objects.equals(left, right);
    }

    private static Iterable<?> iterateElements(Object value) {
        if (value instanceof Collection<?> collection) {
            return collection;
        }
        if (value instanceof Iterable<?> iterable) {
            return iterable;
        }
        if (value != null && value.getClass().isArray()) {
            int length = Array.getLength(value);
            Object[] elements = new Object[length];
            for (int index = 0; index < length; index++) {
                elements[index] = Array.get(value, index);
            }
            return java.util.List.of(elements);
        }
        if (value instanceof Map<?, ?> map) {
            return map.entrySet();
        }
        throw new ConditionException("Value of type " + value.getClass().getName() + " is not iterable");
    }
}
