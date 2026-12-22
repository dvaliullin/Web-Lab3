package web.lab3.models;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class CheckResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DecimalFormatSymbols US_SYMBOLS = DecimalFormatSymbols.getInstance(Locale.US);

    private final double x;
    private final double y;
    private final double r;
    private final boolean hit;
    private final String timestamp;
    private final long executionTimeNanos;

    public CheckResult(double x, double y, double r, boolean hit, String timestamp, long executionTimeNanos) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = timestamp;
        this.executionTimeNanos = executionTimeNanos;
    }

    public static CheckResult of(double x, double y, double r, boolean hit, long executionTimeNanos) {
        String now = LocalDateTime.now().format(TIME_FORMATTER);
        return new CheckResult(x, y, r, hit, now, executionTimeNanos);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public String getFormattedX() {
        return formatDouble(x);
    }

    public String getFormattedY() {
        return formatDouble(y);
    }

    public String getFormattedR() {
        return formatDouble(r);
    }

    private String formatDouble(double value) {
        double normalized = (value == 0.0) ? 0.0 : value;
        return new DecimalFormat("0.####", US_SYMBOLS).format(normalized);
    }

    public String getStatusText() {
        return hit ? "Попадание" : "Промах";
    }

    public String getStatusCssClass() {
        return hit ? "hit" : "miss";
    }
}