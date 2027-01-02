package service;
import datastructure.ArrayStack;

import java.util.*;

/** Evaluates infix expressions while recording every push and reduction on two stacks. */
public final class ExpressionEvaluator {
    public record Step(String token, String action, List<Double> operands, List<String> operators) {}
    public record Result(double value, List<Step> steps, String postfix) {}

    public Result evaluate(String expression) {
        if (expression == null || expression.isBlank()) throw new IllegalArgumentException("Expression is empty");
        List<String> tokens = tokenize(expression);
        ArrayStack<Double> values = new ArrayStack<>();
        ArrayStack<String> operators = new ArrayStack<>();
        List<Step> steps = new ArrayList<>();
        List<String> postfix = new ArrayList<>();
        boolean expectValue = true;

        for (String token : tokens) {
            if (isNumber(token)) {
                if (!expectValue) throw new IllegalArgumentException("Missing operator");
                values.push(Double.parseDouble(token));
                postfix.add(token);
                expectValue = false;
                record(steps, token, "Push operand", values, operators);
            } else if (token.equals("(")) {
                if (!expectValue) throw new IllegalArgumentException("Missing operator before parenthesis");
                operators.push(token);
                record(steps, token, "Push opening parenthesis", values, operators);
            } else if (token.equals(")")) {
                if (expectValue) throw new IllegalArgumentException("Empty or incomplete parenthesis");
                while (!operators.isEmpty() && !operators.peek().equals("("))
                    reduce(values, operators, postfix, steps, token);
                if (operators.isEmpty()) throw new IllegalArgumentException("Unmatched closing parenthesis");
                operators.pop();
                record(steps, token, "Remove opening parenthesis", values, operators);
                expectValue = false;
            } else {
                String op = token;
                if (expectValue) {
                    if (!token.equals("-") && !token.equals("+")) throw new IllegalArgumentException("Operator without left operand");
                    op = token.equals("-") ? "u-" : "u+";
                } else expectValue = true;
                while (!operators.isEmpty() && !operators.peek().equals("(") && shouldReduce(op, operators.peek()))
                    reduce(values, operators, postfix, steps, token);
                operators.push(op);
                record(steps, token, "Push operator", values, operators);
            }
        }

        if (expectValue) throw new IllegalArgumentException("Expression ends with an operator");
        while (!operators.isEmpty()) {
            if (operators.peek().equals("(")) throw new IllegalArgumentException("Unmatched opening parenthesis");
            reduce(values, operators, postfix, steps, "end");
        }
        if (values.size() != 1) throw new IllegalArgumentException("Invalid expression");
        return new Result(values.pop(), List.copyOf(steps), String.join(" ", postfix));
    }

    private boolean shouldReduce(String incoming, String top) {
        return isRightAssociative(incoming) ? precedence(incoming) < precedence(top)
                : precedence(incoming) <= precedence(top);
    }

    private void reduce(ArrayStack<Double> values, ArrayStack<String> operators,
                        List<String> postfix, List<Step> steps, String cause) {
        String op = operators.pop();
        apply(values, op);
        postfix.add(op);
        record(steps, cause, "Apply operator " + op, values, operators);
    }

    private void apply(ArrayStack<Double> values, String op) {
        if (op.equals("u-") || op.equals("u+")) {
            if (values.isEmpty()) throw new IllegalArgumentException("Missing operand");
            double value = values.pop();
            values.push(op.equals("u-") ? -value : value);
            return;
        }
        if (values.size() < 2) throw new IllegalArgumentException("Missing operand");
        double right = values.pop(), left = values.pop();
        double result = switch (op) {
            case "+" -> left + right;
            case "-" -> left - right;
            case "*" -> left * right;
            case "/" -> { if (right == 0.0) throw new ArithmeticException("Division by zero"); yield left / right; }
            case "^" -> Math.pow(left, right);
            default -> throw new IllegalArgumentException("Unknown operator: " + op);
        };
        values.push(result);
    }

    private List<String> tokenize(String input) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < input.length();) {
            char c = input.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }
            if (Character.isDigit(c) || c == '.') {
                int end = i + 1;
                while (end < input.length() && (Character.isDigit(input.charAt(end)) || input.charAt(end) == '.')) end++;
                String number = input.substring(i, end);
                try { Double.parseDouble(number); }
                catch (NumberFormatException ex) { throw new IllegalArgumentException("Invalid number: " + number); }
                result.add(number); i = end;
            } else if ("+-*/^()".indexOf(c) >= 0) { result.add(String.valueOf(c)); i++; }
            else throw new IllegalArgumentException("Invalid character: " + c);
        }
        return result;
    }

    private boolean isNumber(String token) { return Character.isDigit(token.charAt(0)) || token.charAt(0) == '.'; }
    private int precedence(String op) { return switch (op) { case "u+", "u-" -> 4; case "^" -> 3; case "*", "/" -> 2; default -> 1; }; }
    private boolean isRightAssociative(String op) { return op.equals("^") || op.startsWith("u"); }
    private void record(List<Step> steps, String token, String action, ArrayStack<Double> values, ArrayStack<String> operators) {
        steps.add(new Step(token, action, values.snapshot(), operators.snapshot()));
    }
}
