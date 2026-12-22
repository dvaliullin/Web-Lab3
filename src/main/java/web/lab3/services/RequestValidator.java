package web.lab3.services;

import jakarta.servlet.http.HttpServletRequest;
import web.lab3.models.ParsedCoordinates;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class RequestValidator {
    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^[+-]?(\\d+(\\.\\d+)?|\\.\\d+)$");
    private static final Set<Double> ALLOWED_RADII = Set.of(1.0, 2.0, 3.0, 4.0, 5.0);

    public ParsedCoordinates parseAndValidate(HttpServletRequest req) {
        String[] rawX = req.getParameterValues("x");
        String rawY = req.getParameter("y");
        String rawR = req.getParameter("r");
        boolean fromGraph = "true".equals(req.getParameter("fromGraph"));

        validateRequiredParams(rawX, rawY, rawR);

        List<Double> xValues = parseXValues(rawX);
        double y = parseAndValidateY(rawY, fromGraph);
        double r = parseAndValidateRadius(rawR);

        return new ParsedCoordinates(xValues, y, r);
    }

    private void validateRequiredParams(String[] rawX, String rawY, String rawR) {
        if (rawX == null || rawX.length == 0 || isBlank(rawY) || isBlank(rawR)) {
            throw new IllegalArgumentException("Отсутствуют обязательные параметры X, Y или R.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private List<Double> parseXValues(String[] rawX) {
        List<Double> values = new ArrayList<>(rawX.length);
        for (String item : rawX) {
            values.add(parseDouble(item, "X"));
        }
        return values;
    }

    private double parseAndValidateY(String rawY, boolean fromGraph) {
        String normalized = normalizeDecimalString(rawY, "Y");
        if (!fromGraph && !isStrictlyBetweenMinus3And5(normalized)) {
            throw new IllegalArgumentException("Координата Y должна находиться строго в интервале (-3 ... 5).");
        }
        return parseFiniteDouble(normalized, "Y");
    }

    private boolean isStrictlyBetweenMinus3And5(String raw) {
        boolean isNegative = raw.startsWith("-");
        String unsigned = (raw.startsWith("+") || raw.startsWith("-")) ? raw.substring(1) : raw;
        String[] parts = unsigned.split("\\.", -1);
        String intPart = parts[0].replaceFirst("^0+", "");
        String fracPart = parts.length > 1 ? parts[1].replaceFirst("0+$", "") : "";

        if (intPart.isEmpty() && fracPart.isEmpty()) {
            return true;
        }
        if (intPart.isEmpty()) {
            return true;
        }
        if (intPart.length() > 1) {
            return false;
        }
        int digit = intPart.charAt(0) - '0';
        return isNegative ? digit < 3 : digit < 5;
    }

    private double parseAndValidateRadius(String rawR) {
        double r = parseDouble(rawR, "R");
        if (!ALLOWED_RADII.contains(r)) {
            throw new IllegalArgumentException("Недопустимый радиус R. Допустимые значения: 1, 2, 3, 4, 5.");
        }
        return r;
    }

    private double parseDouble(String raw, String paramName) {
        String normalized = normalizeDecimalString(raw, paramName);
        return parseFiniteDouble(normalized, paramName);
    }

    private double parseFiniteDouble(String normalized, String paramName) {
        try {
            double val = Double.parseDouble(normalized);
            if (!Double.isFinite(val)) {
                throw new IllegalArgumentException("Параметр " + paramName + " должен быть конечным числом.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр " + paramName + " не является корректным числом.");
        }
    }

    private String normalizeDecimalString(String raw, String paramName) {
        if (raw == null) {
            throw new IllegalArgumentException("Параметр " + paramName + " не задан.");
        }
        String normalized = raw.trim().replace(',', '.');
        if (!DECIMAL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Параметр " + paramName + " не является корректным числом.");
        }
        return normalized;
    }
}