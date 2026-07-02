package ru.alexander1248.inventory_reimagined.conditions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ConditionCompiler {
    private static final Map<String, ConditionExpression> cache = new ConcurrentHashMap<>();
    private ConditionCompiler() {
    }
    public static void clearCache() {
        cache.clear();
    }

    public static ConditionExpression compile(String source) {
        return cache.computeIfAbsent(source, (code) -> new Parser(code).parse());
    }

    private sealed interface Node extends ConditionExpression permits LiteralNode, VariableNode, ListNode, UnaryNode, BinaryNode {
    }

    private record LiteralNode(Object value) implements Node {
        @Override
        public Object evaluate(Map<String, ?> variables) {
            return value;
        }
    }

    private record VariableNode(String name) implements Node {
        @Override
        public Object evaluate(Map<String, ?> variables) {
            if (!variables.containsKey(name)) {
                throw new ConditionException("Unknown variable: " + name);
            }
            return variables.get(name);
        }
    }

    private record ListNode(List<Node> values) implements Node {
        @Override
        public Object evaluate(Map<String, ?> variables) {
            List<Object> result = new ArrayList<>(values.size());
            for (Node value : values) {
                result.add(value.evaluate(variables));
            }
            return result;
        }
    }

    private record UnaryNode(TokenType operator, Node operand) implements Node {
        @Override
        public Object evaluate(Map<String, ?> variables) {
            Object value = operand.evaluate(variables);
            return switch (operator) {
                case BANG -> !ConditionValues.asBoolean(value);
                case MINUS -> ConditionValues.negate(value);
                case PLUS -> ConditionValues.asNumber(value);
                default -> throw new ConditionException("Unsupported unary operator: " + operator);
            };
        }
    }

    private record BinaryNode(TokenType operator, Node left, Node right) implements Node {
        @Override
        public Object evaluate(Map<String, ?> variables) {
            return switch (operator) {
                case OR_OR -> {
                    Object leftValue = left.evaluate(variables);
                    if (ConditionValues.asBoolean(leftValue)) {
                        yield true;
                    }
                    yield ConditionValues.asBoolean(right.evaluate(variables));
                }
                case AND_AND -> {
                    Object leftValue = left.evaluate(variables);
                    if (!ConditionValues.asBoolean(leftValue)) {
                        yield false;
                    }
                    yield ConditionValues.asBoolean(right.evaluate(variables));
                }
                case EQUAL_EQUAL -> ConditionValues.equalsValue(left.evaluate(variables), right.evaluate(variables));
                case BANG_EQUAL -> !ConditionValues.equalsValue(left.evaluate(variables), right.evaluate(variables));
                case CONTAINS -> ConditionValues.containsValue(left.evaluate(variables), right.evaluate(variables));
                case GREATER -> ConditionValues.compare(left.evaluate(variables), right.evaluate(variables)) > 0;
                case GREATER_EQUAL -> ConditionValues.compare(left.evaluate(variables), right.evaluate(variables)) >= 0;
                case LESS -> ConditionValues.compare(left.evaluate(variables), right.evaluate(variables)) < 0;
                case LESS_EQUAL -> ConditionValues.compare(left.evaluate(variables), right.evaluate(variables)) <= 0;
                case PLUS -> ConditionValues.add(left.evaluate(variables), right.evaluate(variables));
                case MINUS -> ConditionValues.subtract(left.evaluate(variables), right.evaluate(variables));
                case STAR -> ConditionValues.multiply(left.evaluate(variables), right.evaluate(variables));
                case SLASH -> ConditionValues.divide(left.evaluate(variables), right.evaluate(variables));
                case PERCENT -> ConditionValues.modulo(left.evaluate(variables), right.evaluate(variables));
                default -> throw new ConditionException("Unsupported binary operator: " + operator);
            };
        }
    }

    private static final class Parser {
        private final List<Token> tokens;
        private int current;

        private Parser(String source) {
            this.tokens = new Lexer(source).scanTokens();
        }

        public ConditionExpression parse() {
            Node expression = parseOr();
            expect(TokenType.EOF, "Unexpected trailing input");
            return expression;
        }

        private Node parseOr() {
            Node expression = parseAnd();
            while (match(TokenType.OR_OR)) {
                TokenType operator = previous().type();
                Node right = parseAnd();
                expression = new BinaryNode(operator, expression, right);
            }
            return expression;
        }

        private Node parseAnd() {
            Node expression = parseEquality();
            while (match(TokenType.AND_AND)) {
                TokenType operator = previous().type();
                Node right = parseEquality();
                expression = new BinaryNode(operator, expression, right);
            }
            return expression;
        }

        private Node parseEquality() {
            Node expression = parseComparison();
            while (match(TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL, TokenType.CONTAINS)) {
                TokenType operator = previous().type();
                Node right = parseComparison();
                expression = new BinaryNode(operator, expression, right);
            }
            return expression;
        }

        private Node parseComparison() {
            Node expression = parseTerm();
            while (match(TokenType.GREATER, TokenType.GREATER_EQUAL, TokenType.LESS, TokenType.LESS_EQUAL)) {
                TokenType operator = previous().type();
                Node right = parseTerm();
                expression = new BinaryNode(operator, expression, right);
            }
            return expression;
        }

        private Node parseTerm() {
            Node expression = parseFactor();
            while (match(TokenType.PLUS, TokenType.MINUS)) {
                TokenType operator = previous().type();
                Node right = parseFactor();
                expression = new BinaryNode(operator, expression, right);
            }
            return expression;
        }

        private Node parseFactor() {
            Node expression = parseUnary();
            while (match(TokenType.STAR, TokenType.SLASH, TokenType.PERCENT)) {
                TokenType operator = previous().type();
                Node right = parseUnary();
                expression = new BinaryNode(operator, expression, right);
            }
            return expression;
        }

        private Node parseUnary() {
            if (match(TokenType.BANG, TokenType.MINUS, TokenType.PLUS)) {
                TokenType operator = previous().type();
                Node operand = parseUnary();
                return new UnaryNode(operator, operand);
            }
            return parsePrimary();
        }

        private Node parsePrimary() {
            if (match(TokenType.FALSE)) {
                return new LiteralNode(false);
            }
            if (match(TokenType.TRUE)) {
                return new LiteralNode(true);
            }
            if (match(TokenType.NULL)) {
                return new LiteralNode(null);
            }
            if (match(TokenType.NUMBER, TokenType.STRING)) {
                return new LiteralNode(previous().literal());
            }
            if (match(TokenType.IDENTIFIER)) {
                return new VariableNode(previous().lexeme());
            }
            if (match(TokenType.LEFT_PAREN)) {
                Node expression = parseOr();
                expect(TokenType.RIGHT_PAREN, "Expected ')' after expression");
                return expression;
            }
            if (match(TokenType.LEFT_BRACKET)) {
                List<Node> values = new ArrayList<>();
                if (!check(TokenType.RIGHT_BRACKET)) {
                    do {
                        values.add(parseOr());
                    } while (match(TokenType.COMMA));
                }
                expect(TokenType.RIGHT_BRACKET, "Expected ']' after list literal");
                return new ListNode(values);
            }
            throw error(peek(), "Expected expression");
        }

        private boolean match(TokenType... types) {
            for (TokenType type : types) {
                if (check(type)) {
                    advance();
                    return true;
                }
            }
            return false;
        }

        private Token expect(TokenType type, String message) {
            if (check(type)) {
                return advance();
            }
            throw error(peek(), message);
        }

        private boolean check(TokenType type) {
            if (isAtEnd()) {
                return type == TokenType.EOF;
            }
            return peek().type() == type;
        }

        private Token advance() {
            if (!isAtEnd()) {
                current++;
            }
            return previous();
        }

        private boolean isAtEnd() {
            return peek().type() == TokenType.EOF;
        }

        private Token peek() {
            return tokens.get(current);
        }

        private Token previous() {
            return tokens.get(current - 1);
        }

        private ConditionException error(Token token, String message) {
            return new ConditionException(message + " at token '" + token.lexeme() + "'");
        }
    }

    private static final class Lexer {
        private final String source;
        private final List<Token> tokens = new ArrayList<>();
        private int start;
        private int current;

        private Lexer(String source) {
            this.source = source;
        }

        public List<Token> scanTokens() {
            while (!isAtEnd()) {
                start = current;
                scanToken();
            }
            tokens.add(new Token(TokenType.EOF, "", null));
            return tokens;
        }

        private void scanToken() {
            char character = advance();
            switch (character) {
                case '(' -> addToken(TokenType.LEFT_PAREN);
                case ')' -> addToken(TokenType.RIGHT_PAREN);
                case '[' -> addToken(TokenType.LEFT_BRACKET);
                case ']' -> addToken(TokenType.RIGHT_BRACKET);
                case ',' -> addToken(TokenType.COMMA);
                case '+' -> addToken(TokenType.PLUS);
                case '-' -> addToken(TokenType.MINUS);
                case '*' -> addToken(TokenType.STAR);
                case '/' -> addToken(TokenType.SLASH);
                case '%' -> addToken(TokenType.PERCENT);
                case '!' -> addToken(match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
                case '=' -> {
                    if (match('=')) {
                        addToken(TokenType.EQUAL_EQUAL);
                    } else {
                        throw error("Unexpected '='. Did you mean '=='?");
                    }
                }
                case '>' -> addToken(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
                case '<' -> addToken(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
                case '&' -> {
                    if (match('&')) {
                        addToken(TokenType.AND_AND);
                    } else {
                        throw error("Unexpected '&'. Did you mean '&&'?");
                    }
                }
                case '|' -> {
                    if (match('|')) {
                        addToken(TokenType.OR_OR);
                    } else {
                        throw error("Unexpected '|'. Did you mean '||'?");
                    }
                }
                case '"', '\'' -> scanString(character);
                case ' ', '\r', '\t', '\n' -> {
                }
                default -> {
                    if (isDigit(character)) {
                        scanNumber();
                    } else if (isIdentifierStart(character)) {
                        scanIdentifier();
                    } else {
                        throw error("Unexpected character: " + character);
                    }
                }
            }
        }

        private void scanString(char quote) {
            StringBuilder builder = new StringBuilder();
            while (!isAtEnd() && peek() != quote) {
                char character = advance();
                if (character == '\\') {
                    if (isAtEnd()) {
                        throw error("Unterminated escape sequence");
                    }
                    char escaped = advance();
                    builder.append(switch (escaped) {
                        case 'n' -> '\n';
                        case 'r' -> '\r';
                        case 't' -> '\t';
                        case '\\' -> '\\';
                        case '\'' -> '\'';
                        case '"' -> '"';
                        default -> escaped;
                    });
                } else {
                    builder.append(character);
                }
            }

            if (isAtEnd()) {
                throw error("Unterminated string");
            }

            advance();
            addToken(TokenType.STRING, builder.toString());
        }

        private void scanNumber() {
            while (isDigit(peek())) {
                advance();
            }

            if (peek() == '.' && isDigit(peekNext())) {
                advance();
                while (isDigit(peek())) {
                    advance();
                }
            }

            String lexeme = source.substring(start, current);
            addToken(TokenType.NUMBER, Double.parseDouble(lexeme));
        }

        private void scanIdentifier() {
            while (isIdentifierPart(peek())) {
                advance();
            }

            String lexeme = source.substring(start, current);
            TokenType type = switch (lexeme) {
                case "true" -> TokenType.TRUE;
                case "false" -> TokenType.FALSE;
                case "null" -> TokenType.NULL;
                case "contains" -> TokenType.CONTAINS;
                default -> TokenType.IDENTIFIER;
            };
            addToken(type);
        }

        private boolean match(char expected) {
            if (isAtEnd() || source.charAt(current) != expected) {
                return false;
            }
            current++;
            return true;
        }

        private char peek() {
            if (isAtEnd()) {
                return '\0';
            }
            return source.charAt(current);
        }

        private char peekNext() {
            if (current + 1 >= source.length()) {
                return '\0';
            }
            return source.charAt(current + 1);
        }

        private boolean isAtEnd() {
            return current >= source.length();
        }

        private char advance() {
            return source.charAt(current++);
        }

        private void addToken(TokenType type) {
            addToken(type, null);
        }

        private void addToken(TokenType type, Object literal) {
            String lexeme = source.substring(start, current);
            tokens.add(new Token(type, lexeme, literal));
        }

        private boolean isDigit(char character) {
            return character >= '0' && character <= '9';
        }

        private boolean isIdentifierStart(char character) {
            return Character.isLetter(character) || character == '_';
        }

        private boolean isIdentifierPart(char character) {
            return Character.isLetterOrDigit(character) || character == '_';
        }

        private ConditionException error(String message) {
            return new ConditionException(message + " at position " + start);
        }
    }

    private enum TokenType {
        LEFT_PAREN,
        RIGHT_PAREN,
        LEFT_BRACKET,
        RIGHT_BRACKET,
        COMMA,
        PLUS,
        MINUS,
        STAR,
        SLASH,
        PERCENT,
        BANG,
        BANG_EQUAL,
        EQUAL_EQUAL,
        CONTAINS,
        GREATER,
        GREATER_EQUAL,
        LESS,
        LESS_EQUAL,
        AND_AND,
        OR_OR,
        IDENTIFIER,
        STRING,
        NUMBER,
        TRUE,
        FALSE,
        NULL,
        EOF
    }

    private record Token(TokenType type, String lexeme, Object literal) {
    }
}
