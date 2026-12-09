package web.lab3.services;

import jakarta.servlet.http.HttpServletRequest;
import web.lab3.models.ParsedCoordinates;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RequestValidator {
    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^[+-]?(\\d+(\\.\\d+)?|\\.\\d+)$");
    private static final List<BigDecimal> ALLOWED_RADII = List.of(
            BigDecimal.valueOf(1),
            BigDecimal.valueOf(2),
            BigDecimal.valueOf(3),
            BigDecimal.valueOf(4),
            BigDecimal.valueOf(5));

    public ParsedCoordinates parseAndValidate(HttpServletRequest req) {
        String[] rawX = req.getParameterValues("x");
        String rawY = req.getParameter("y");
        String rawR = req.getParameter("r");

        validateRequiredParams(rawX, rawY, rawR);

        List<BigDecimal> xValues = parseXValues(rawX);
        BigDecimal y = parseBigDecimal(rawY, "Y");
        BigDecimal r = parseAndValidateRadius(rawR);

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

    private List<BigDecimal> parseXValues(String[] rawX) {
        List<BigDecimal> values = new ArrayList<>(rawX.length);
        for (String item : rawX) {
            values.add(parseBigDecimal(item, "X"));
        }
        return values;
    }

    private BigDecimal parseAndValidateRadius(String rawR) {
        BigDecimal r = parseBigDecimal(rawR, "R");
        if (!isAllowedRadius(r)) {
            throw new IllegalArgumentException("Недопустимый радиус R. Допустимые значения: 1, 2, 3, 4, 5.");
        }
        return r;
    }

    private boolean isAllowedRadius(BigDecimal r) {
        return ALLOWED_RADII.stream().anyMatch(allowed -> allowed.compareTo(r) == 0);
    }

    private BigDecimal parseBigDecimal(String raw, String paramName) {
        String normalized = normalizeDecimalString(raw, paramName);
        return new BigDecimal(normalized);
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