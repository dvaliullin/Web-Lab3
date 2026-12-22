package web.lab3.services;

public class AreaChecker {

    public boolean isPointInArea(double x, double y, double r) {
        return isInFirstQuadrantTriangle(x, y, r)
                || isInSecondQuadrantCircle(x, y, r)
                || isInThirdQuadrantSquare(x, y, r);
    }

    private boolean isInFirstQuadrantTriangle(double x, double y, double r) {
        return x >= 0 && y >= 0 && (x + 2 * y <= r);
    }

    private boolean isInSecondQuadrantCircle(double x, double y, double r) {
        double halfR = r / 2.0;
        return x <= 0 && y >= 0 && (x * x + y * y <= halfR * halfR);
    }

    private boolean isInThirdQuadrantSquare(double x, double y, double r) {
        return x <= 0 && y <= 0 && x >= -r && y >= -r;
    }
}