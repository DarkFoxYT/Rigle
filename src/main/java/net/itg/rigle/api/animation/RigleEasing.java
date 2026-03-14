package net.itg.rigle.api.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.DoubleUnaryOperator;
import net.itg.rigle.util.RigleMathUtil;

@FunctionalInterface
public interface RigleEasing {
    RigleEasing LINEAR = named("linear", t -> t);
    RigleEasing EASE = named("ease", t -> t * t * (3.0D - (2.0D * t)));
    RigleEasing EASE_IN = named("ease_in", t -> t * t);
    RigleEasing EASE_OUT = named("ease_out", t -> 1.0D - Math.pow(1.0D - t, 2.0D));
    RigleEasing EASE_IN_OUT = named("ease_in_out", t -> t < 0.5D ? 2.0D * t * t : 1.0D - Math.pow(-2.0D * t + 2.0D, 2.0D) / 2.0D);
    RigleEasing SINE_IN = named("sine_in", t -> 1.0D - Math.cos((t * Math.PI) / 2.0D));
    RigleEasing SINE_OUT = named("sine_out", t -> Math.sin((t * Math.PI) / 2.0D));
    RigleEasing SINE_IN_OUT = named("sine_in_out", t -> -(Math.cos(Math.PI * t) - 1.0D) / 2.0D);
    RigleEasing QUAD_IN = named("quad_in", t -> t * t);
    RigleEasing QUAD_OUT = named("quad_out", t -> 1.0D - (1.0D - t) * (1.0D - t));
    RigleEasing QUAD_IN_OUT = named("quad_in_out", t -> t < 0.5D ? 2.0D * t * t : 1.0D - Math.pow(-2.0D * t + 2.0D, 2.0D) / 2.0D);
    RigleEasing CUBIC_IN = named("cubic_in", t -> t * t * t);
    RigleEasing CUBIC_OUT = named("cubic_out", t -> 1.0D - Math.pow(1.0D - t, 3.0D));
    RigleEasing CUBIC_IN_OUT = named("cubic_in_out", t -> t < 0.5D ? 4.0D * t * t * t : 1.0D - Math.pow(-2.0D * t + 2.0D, 3.0D) / 2.0D);
    RigleEasing QUART_IN = named("quart_in", t -> Math.pow(t, 4.0D));
    RigleEasing QUART_OUT = named("quart_out", t -> 1.0D - Math.pow(1.0D - t, 4.0D));
    RigleEasing QUART_IN_OUT = named("quart_in_out", t -> t < 0.5D ? 8.0D * Math.pow(t, 4.0D) : 1.0D - Math.pow(-2.0D * t + 2.0D, 4.0D) / 2.0D);
    RigleEasing QUINT_IN = named("quint_in", t -> Math.pow(t, 5.0D));
    RigleEasing QUINT_OUT = named("quint_out", t -> 1.0D - Math.pow(1.0D - t, 5.0D));
    RigleEasing QUINT_IN_OUT = named("quint_in_out", t -> t < 0.5D ? 16.0D * Math.pow(t, 5.0D) : 1.0D - Math.pow(-2.0D * t + 2.0D, 5.0D) / 2.0D);
    RigleEasing EXPO_IN = named("expo_in", t -> t <= 0.0D ? 0.0D : Math.pow(2.0D, 10.0D * t - 10.0D));
    RigleEasing EXPO_OUT = named("expo_out", t -> t >= 1.0D ? 1.0D : 1.0D - Math.pow(2.0D, -10.0D * t));
    RigleEasing EXPO_IN_OUT = named("expo_in_out", t -> {
        if (t <= 0.0D) {
            return 0.0D;
        }
        if (t >= 1.0D) {
            return 1.0D;
        }
        return t < 0.5D
            ? Math.pow(2.0D, 20.0D * t - 10.0D) / 2.0D
            : (2.0D - Math.pow(2.0D, -20.0D * t + 10.0D)) / 2.0D;
    });
    RigleEasing CIRC_IN = named("circ_in", t -> 1.0D - Math.sqrt(1.0D - t * t));
    RigleEasing CIRC_OUT = named("circ_out", t -> Math.sqrt(1.0D - Math.pow(t - 1.0D, 2.0D)));
    RigleEasing CIRC_IN_OUT = named("circ_in_out", t -> t < 0.5D
        ? (1.0D - Math.sqrt(1.0D - Math.pow(2.0D * t, 2.0D))) / 2.0D
        : (Math.sqrt(1.0D - Math.pow(-2.0D * t + 2.0D, 2.0D)) + 1.0D) / 2.0D);
    RigleEasing BACK_IN = named("back_in", t -> {
        double c1 = 1.70158D;
        double c3 = c1 + 1.0D;
        return c3 * t * t * t - c1 * t * t;
    });
    RigleEasing BACK_OUT = named("back_out", t -> {
        double c1 = 1.70158D;
        double c3 = c1 + 1.0D;
        double shifted = t - 1.0D;
        return 1.0D + c3 * Math.pow(shifted, 3.0D) + c1 * Math.pow(shifted, 2.0D);
    });
    RigleEasing BACK_IN_OUT = named("back_in_out", t -> {
        double c1 = 1.70158D;
        double c2 = c1 * 1.525D;
        return t < 0.5D
            ? Math.pow(2.0D * t, 2.0D) * (((c2 + 1.0D) * 2.0D * t) - c2) / 2.0D
            : (Math.pow(2.0D * t - 2.0D, 2.0D) * (((c2 + 1.0D) * (t * 2.0D - 2.0D)) + c2) + 2.0D) / 2.0D;
    });
    RigleEasing ELASTIC_IN = named("elastic_in", t -> {
        if (t <= 0.0D) {
            return 0.0D;
        }
        if (t >= 1.0D) {
            return 1.0D;
        }
        double c4 = (2.0D * Math.PI) / 3.0D;
        return -Math.pow(2.0D, 10.0D * t - 10.0D) * Math.sin((t * 10.0D - 10.75D) * c4);
    });
    RigleEasing ELASTIC_OUT = named("elastic_out", t -> {
        if (t <= 0.0D) {
            return 0.0D;
        }
        if (t >= 1.0D) {
            return 1.0D;
        }
        double c4 = (2.0D * Math.PI) / 3.0D;
        return Math.pow(2.0D, -10.0D * t) * Math.sin((t * 10.0D - 0.75D) * c4) + 1.0D;
    });
    RigleEasing ELASTIC_IN_OUT = named("elastic_in_out", t -> {
        if (t <= 0.0D) {
            return 0.0D;
        }
        if (t >= 1.0D) {
            return 1.0D;
        }
        double c5 = (2.0D * Math.PI) / 4.5D;
        return t < 0.5D
            ? -(Math.pow(2.0D, 20.0D * t - 10.0D) * Math.sin((20.0D * t - 11.125D) * c5)) / 2.0D
            : (Math.pow(2.0D, -20.0D * t + 10.0D) * Math.sin((20.0D * t - 11.125D) * c5)) / 2.0D + 1.0D;
    });
    RigleEasing BOUNCE_OUT = named("bounce_out", RigleEasing::bounceOut);
    RigleEasing BOUNCE_IN = named("bounce_in", t -> 1.0D - bounceOut(1.0D - t));
    RigleEasing BOUNCE_IN_OUT = named("bounce_in_out", t -> t < 0.5D
        ? (1.0D - bounceOut(1.0D - 2.0D * t)) / 2.0D
        : (1.0D + bounceOut(2.0D * t - 1.0D)) / 2.0D);
    RigleEasing SMOOTHSTEP = named("smoothstep", t -> t * t * (3.0D - 2.0D * t));
    RigleEasing SMOOTHERSTEP = named("smootherstep", t -> t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D));

    Map<String, RigleEasing> NAMED = Map.ofEntries(
        Map.entry("linear", LINEAR),
        Map.entry("ease", EASE),
        Map.entry("easein", EASE_IN),
        Map.entry("easeout", EASE_OUT),
        Map.entry("easeinout", EASE_IN_OUT),
        Map.entry("in", EASE_IN),
        Map.entry("out", EASE_OUT),
        Map.entry("inout", EASE_IN_OUT),
        Map.entry("sinein", SINE_IN),
        Map.entry("sineout", SINE_OUT),
        Map.entry("sineinout", SINE_IN_OUT),
        Map.entry("quadin", QUAD_IN),
        Map.entry("quadout", QUAD_OUT),
        Map.entry("quadinout", QUAD_IN_OUT),
        Map.entry("cubicin", CUBIC_IN),
        Map.entry("cubicout", CUBIC_OUT),
        Map.entry("cubicinout", CUBIC_IN_OUT),
        Map.entry("quartin", QUART_IN),
        Map.entry("quartout", QUART_OUT),
        Map.entry("quartinout", QUART_IN_OUT),
        Map.entry("quintin", QUINT_IN),
        Map.entry("quintout", QUINT_OUT),
        Map.entry("quintinout", QUINT_IN_OUT),
        Map.entry("expoin", EXPO_IN),
        Map.entry("expoout", EXPO_OUT),
        Map.entry("expoinout", EXPO_IN_OUT),
        Map.entry("circin", CIRC_IN),
        Map.entry("circout", CIRC_OUT),
        Map.entry("circinout", CIRC_IN_OUT),
        Map.entry("backin", BACK_IN),
        Map.entry("backout", BACK_OUT),
        Map.entry("backinout", BACK_IN_OUT),
        Map.entry("elasticin", ELASTIC_IN),
        Map.entry("elasticout", ELASTIC_OUT),
        Map.entry("elasticinout", ELASTIC_IN_OUT),
        Map.entry("bouncein", BOUNCE_IN),
        Map.entry("bounceout", BOUNCE_OUT),
        Map.entry("bounceinout", BOUNCE_IN_OUT),
        Map.entry("smoothstep", SMOOTHSTEP),
        Map.entry("smootherstep", SMOOTHERSTEP)
    );

    float apply(float t);

    static Optional<RigleEasing> tryParse(String value) {
        if (value == null || value.isBlank()) {
            return Optional.of(LINEAR);
        }

        String trimmed = value.trim();
        RigleEasing named = NAMED.get(normalizeKey(trimmed));

        if (named != null) {
            return Optional.of(named);
        }

        if (!looksLikeExpression(trimmed)) {
            return Optional.empty();
        }

        try {
            return Optional.of(expression(trimmed));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    static RigleEasing fromString(String value) {
        return tryParse(value).orElse(LINEAR);
    }

    private static RigleEasing named(String name, DoubleUnaryOperator operator) {
        return new NamedEasing(name, operator);
    }

    private static RigleEasing expression(String expression) {
        MathNode node = new MathParser(expression).parse();
        return new ExpressionEasing(expression, node);
    }

    private static String normalizeKey(String value) {
        return value.toLowerCase(Locale.ROOT)
            .replace(" ", "")
            .replace("-", "")
            .replace("_", "");
    }

    private static boolean looksLikeExpression(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.startsWith("math:")
            || normalized.startsWith("expr:")
            || normalized.contains("(")
            || normalized.contains(")")
            || normalized.contains("+")
            || normalized.contains("*")
            || normalized.contains("/")
            || normalized.contains("^")
            || normalized.contains("t")
            || normalized.contains("x")
            || normalized.contains("pi");
    }

    private static double bounceOut(double t) {
        double n1 = 7.5625D;
        double d1 = 2.75D;

        if (t < 1.0D / d1) {
            return n1 * t * t;
        }
        if (t < 2.0D / d1) {
            double shifted = t - 1.5D / d1;
            return n1 * shifted * shifted + 0.75D;
        }
        if (t < 2.5D / d1) {
            double shifted = t - 2.25D / d1;
            return n1 * shifted * shifted + 0.9375D;
        }

        double shifted = t - 2.625D / d1;
        return n1 * shifted * shifted + 0.984375D;
    }

    record NamedEasing(String name, DoubleUnaryOperator operator) implements RigleEasing {
        @Override
        public float apply(float t) {
            return RigleMathUtil.clamp01((float) this.operator.applyAsDouble(RigleMathUtil.clamp01(t)));
        }

        @Override
        public String toString() {
            return this.name;
        }
    }

    record ExpressionEasing(String expression, MathNode node) implements RigleEasing {
        @Override
        public float apply(float t) {
            double clamped = RigleMathUtil.clamp01(t);
            return RigleMathUtil.clamp01((float) this.node.evaluate(clamped));
        }

        @Override
        public String toString() {
            return "math:" + this.expression;
        }
    }

    @FunctionalInterface
    interface MathNode {
        double evaluate(double t);
    }

    final class MathParser {
        private final String expression;
        private int index;

        private MathParser(String expression) {
            String trimmed = expression.trim();
            if (trimmed.regionMatches(true, 0, "math:", 0, 5)) {
                trimmed = trimmed.substring(5);
            } else if (trimmed.regionMatches(true, 0, "expr:", 0, 5)) {
                trimmed = trimmed.substring(5);
            }

            this.expression = trimmed;
        }

        private MathNode parse() {
            MathNode node = parseExpression();
            skipWhitespace();

            if (this.index != this.expression.length()) {
                throw new IllegalArgumentException("Unexpected token at position " + this.index);
            }

            return node;
        }

        private MathNode parseExpression() {
            MathNode node = parseTerm();

            while (true) {
                skipWhitespace();

                if (match('+')) {
                    MathNode right = parseTerm();
                    MathNode left = node;
                    node = t -> left.evaluate(t) + right.evaluate(t);
                } else if (match('-')) {
                    MathNode right = parseTerm();
                    MathNode left = node;
                    node = t -> left.evaluate(t) - right.evaluate(t);
                } else {
                    return node;
                }
            }
        }

        private MathNode parseTerm() {
            MathNode node = parsePower();

            while (true) {
                skipWhitespace();

                if (match('*')) {
                    MathNode right = parsePower();
                    MathNode left = node;
                    node = t -> left.evaluate(t) * right.evaluate(t);
                } else if (match('/')) {
                    MathNode right = parsePower();
                    MathNode left = node;
                    node = t -> left.evaluate(t) / right.evaluate(t);
                } else {
                    return node;
                }
            }
        }

        private MathNode parsePower() {
            MathNode left = parseUnary();
            skipWhitespace();

            if (match('^')) {
                MathNode right = parsePower();
                return t -> Math.pow(left.evaluate(t), right.evaluate(t));
            }

            return left;
        }

        private MathNode parseUnary() {
            skipWhitespace();

            if (match('+')) {
                return parseUnary();
            }

            if (match('-')) {
                MathNode node = parseUnary();
                return t -> -node.evaluate(t);
            }

            return parsePrimary();
        }

        private MathNode parsePrimary() {
            skipWhitespace();

            if (match('(')) {
                MathNode node = parseExpression();
                expect(')');
                return node;
            }

            if (peekLetter()) {
                String identifier = parseIdentifier().toLowerCase(Locale.ROOT);

                if (identifier.equals("t") || identifier.equals("x")) {
                    return t -> t;
                }

                if (identifier.equals("pi")) {
                    return t -> Math.PI;
                }

                if (identifier.equals("e")) {
                    return t -> Math.E;
                }

                skipWhitespace();

                if (!match('(')) {
                    throw new IllegalArgumentException("Unknown symbol '" + identifier + "'");
                }

                List<MathNode> arguments = new ArrayList<>();
                skipWhitespace();

                if (!match(')')) {
                    do {
                        arguments.add(parseExpression());
                        skipWhitespace();
                    } while (match(','));

                    expect(')');
                }

                return buildFunction(identifier, arguments);
            }

            return parseNumber();
        }

        private MathNode buildFunction(String identifier, List<MathNode> arguments) {
            return switch (identifier) {
                case "sin" -> unary(arguments, Math::sin);
                case "cos" -> unary(arguments, Math::cos);
                case "tan" -> unary(arguments, Math::tan);
                case "asin" -> unary(arguments, Math::asin);
                case "acos" -> unary(arguments, Math::acos);
                case "atan" -> unary(arguments, Math::atan);
                case "sqrt" -> unary(arguments, Math::sqrt);
                case "cbrt" -> unary(arguments, Math::cbrt);
                case "abs" -> unary(arguments, Math::abs);
                case "floor" -> unary(arguments, Math::floor);
                case "ceil" -> unary(arguments, Math::ceil);
                case "round" -> unary(arguments, value -> (double) Math.round(value));
                case "log" -> unary(arguments, Math::log);
                case "log10" -> unary(arguments, Math::log10);
                case "exp" -> unary(arguments, Math::exp);
                case "pow" -> binary(arguments, Math::pow);
                case "min" -> binary(arguments, Math::min);
                case "max" -> binary(arguments, Math::max);
                case "clamp" -> ternary(arguments, (a, b, c) -> Math.max(b, Math.min(c, a)));
                case "lerp" -> ternary(arguments, (a, b, c) -> a + ((b - a) * c));
                default -> throw new IllegalArgumentException("Unknown function '" + identifier + "'");
            };
        }

        private MathNode unary(List<MathNode> arguments, DoubleUnaryOperator operator) {
            if (arguments.size() != 1) {
                throw new IllegalArgumentException("Expected 1 argument");
            }

            MathNode argument = arguments.getFirst();
            return t -> operator.applyAsDouble(argument.evaluate(t));
        }

        private MathNode binary(List<MathNode> arguments, java.util.function.DoubleBinaryOperator operator) {
            if (arguments.size() != 2) {
                throw new IllegalArgumentException("Expected 2 arguments");
            }

            MathNode left = arguments.get(0);
            MathNode right = arguments.get(1);
            return t -> operator.applyAsDouble(left.evaluate(t), right.evaluate(t));
        }

        private MathNode ternary(List<MathNode> arguments, TernaryOperator operator) {
            if (arguments.size() != 3) {
                throw new IllegalArgumentException("Expected 3 arguments");
            }

            MathNode first = arguments.get(0);
            MathNode second = arguments.get(1);
            MathNode third = arguments.get(2);
            return t -> operator.apply(first.evaluate(t), second.evaluate(t), third.evaluate(t));
        }

        private MathNode parseNumber() {
            skipWhitespace();
            int start = this.index;

            while (this.index < this.expression.length()) {
                char current = this.expression.charAt(this.index);
                if (Character.isDigit(current) || current == '.') {
                    this.index++;
                    continue;
                }
                break;
            }

            if (start == this.index) {
                throw new IllegalArgumentException("Expected number at position " + this.index);
            }

            double value = Double.parseDouble(this.expression.substring(start, this.index));
            return t -> value;
        }

        private String parseIdentifier() {
            int start = this.index;

            while (this.index < this.expression.length()) {
                char current = this.expression.charAt(this.index);
                if (Character.isLetterOrDigit(current) || current == '_') {
                    this.index++;
                    continue;
                }
                break;
            }

            return this.expression.substring(start, this.index);
        }

        private boolean peekLetter() {
            skipWhitespace();
            return this.index < this.expression.length()
                && (Character.isLetter(this.expression.charAt(this.index)) || this.expression.charAt(this.index) == '_');
        }

        private boolean match(char expected) {
            skipWhitespace();

            if (this.index < this.expression.length() && this.expression.charAt(this.index) == expected) {
                this.index++;
                return true;
            }

            return false;
        }

        private void expect(char expected) {
            if (!match(expected)) {
                throw new IllegalArgumentException("Expected '" + expected + "' at position " + this.index);
            }
        }

        private void skipWhitespace() {
            while (this.index < this.expression.length() && Character.isWhitespace(this.expression.charAt(this.index))) {
                this.index++;
            }
        }
    }

    @FunctionalInterface
    interface TernaryOperator {
        double apply(double first, double second, double third);
    }
}
