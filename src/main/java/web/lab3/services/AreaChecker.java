package web.lab3.services;

import java.math.BigDecimal;

public class AreaChecker {
    private static final BigDecimal TWO = BigDecimal.valueOf(2);
    private static final BigDecimal FOUR = BigDecimal.valueOf(4);

    public boolean isPointInArea(BigDecimal x, BigDecimal y, BigDecimal r) {
        return isInFirstQuadrantTriangle(x, y, r)
                || isInSecondQuadrantCircle(x, y, r)
                || isInThirdQuadrantSquare(x, y, r);
    }

    private boolean isInFirstQuadrantTriangle(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (x.compareTo(BigDecimal.ZERO) < 0 || y.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        return x.add(y.multiply(TWO)).compareTo(r) <= 0;
    }

    private boolean isInSecondQuadrantCircle(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (x.compareTo(BigDecimal.ZERO) > 0 || y.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        BigDecimal left = x.multiply(x).add(y.multiply(y)).multiply(FOUR);
        BigDecimal right = r.multiply(r);
        return left.compareTo(right) <= 0;
    }

    private boolean isInThirdQuadrantSquare(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (x.compareTo(BigDecimal.ZERO) > 0 || y.compareTo(BigDecimal.ZERO) > 0) {
            return false;
        }
        BigDecimal negR = r.negate();
        return x.compareTo(negR) >= 0 && y.compareTo(negR) >= 0;
    }
}