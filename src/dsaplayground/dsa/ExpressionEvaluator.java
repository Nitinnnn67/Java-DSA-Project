package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Uses CustomStack to convert Infix expressions to Postfix (Shunting-Yard)
 * and record step-by-step snapshots for Stack visualization.
 */
public class ExpressionEvaluator {
    public static final class Step {
        public final String token;
        public final List<String> stackSnapshot;
        public final String postfixSoFar;
        public final String action;

        Step(String token, List<String> stackSnapshot, String postfixSoFar, String action) {
            this.token = token;
            this.stackSnapshot = stackSnapshot;
            this.postfixSoFar = postfixSoFar;
            this.action = action;
        }
    }

    public static List<Step> infixToPostfixSteps(String expression) {
        List<Step> steps = new ArrayList<>();
        CustomStack<String> opStack = new CustomStack<>(64);
        StringBuilder postfix = new StringBuilder();
        List<String> tokens = tokenize(expression);

        for (String token : tokens) {
            if (isNumber(token) || Character.isLetter(token.charAt(0))) {
                if (postfix.length() > 0) postfix.append(' ');
                postfix.append(token);
                steps.add(new Step(token, opStack.toList(), postfix.toString(),
                        "Operand '" + token + "' -> append to Postfix"));
            } else if ("(".equals(token)) {
                opStack.push(token);
                steps.add(new Step(token, opStack.toList(), postfix.toString(),
                        "Push '(' onto operator stack"));
            } else if (")".equals(token)) {
                while (!opStack.isEmpty() && !"(".equals(opStack.peek())) {
                    if (postfix.length() > 0) postfix.append(' ');
                    postfix.append(opStack.pop());
                }
                if (!opStack.isEmpty() && "(".equals(opStack.peek())) {
                    opStack.pop();
                }
                steps.add(new Step(token, opStack.toList(), postfix.toString(),
                        "Pop operators until '(' matched"));
            } else if (isOperator(token)) {
                while (!opStack.isEmpty() && isOperator(opStack.peek())
                        && precedence(opStack.peek()) >= precedence(token)) {
                    if (postfix.length() > 0) postfix.append(' ');
                    postfix.append(opStack.pop());
                }
                opStack.push(token);
                steps.add(new Step(token, opStack.toList(), postfix.toString(),
                        "Push operator '" + token + "' after popping higher/equal precedence"));
            }
        }

        while (!opStack.isEmpty()) {
            String top = opStack.pop();
            if (!"(".equals(top)) {
                if (postfix.length() > 0) postfix.append(' ');
                postfix.append(top);
            }
            steps.add(new Step("EOF", opStack.toList(), postfix.toString(),
                    "Pop remaining operator '" + top + "' to Postfix"));
        }
        return steps;
    }

    public static Double evaluatePostfix(String postfix) {
        if (postfix == null || postfix.trim().isEmpty()) return null;
        CustomStack<Double> stack = new CustomStack<>(64);
        for (String tok : postfix.trim().split("\\s+")) {
            if (isNumber(tok)) {
                stack.push(Double.parseDouble(tok));
            } else if (isOperator(tok)) {
                if (stack.size() < 2) return null;
                double b = stack.pop();
                double a = stack.pop();
                switch (tok) {
                    case "+" -> stack.push(a + b);
                    case "-" -> stack.push(a - b);
                    case "*" -> stack.push(a * b);
                    case "/" -> {
                        if (b == 0) return null;
                        stack.push(a / b);
                    }
                    case "^" -> stack.push(Math.pow(a, b));
                    default -> {
                        return null;
                    }
                }
            } else {
                return null;
            }
        }
        return stack.size() == 1 ? stack.pop() : null;
    }

    private static List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        if (expr == null) return tokens;
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (Character.isDigit(c)) {
                int start = i;
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    i++;
                }
                tokens.add(expr.substring(start, i));
            } else {
                tokens.add(String.valueOf(c));
                i++;
            }
        }
        return tokens;
    }

    private static boolean isNumber(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isOperator(String s) {
        return "+".equals(s) || "-".equals(s) || "*".equals(s) || "/".equals(s) || "^".equals(s);
    }

    private static int precedence(String op) {
        return switch (op) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            case "^" -> 3;
            default -> 0;
        };
    }
}
