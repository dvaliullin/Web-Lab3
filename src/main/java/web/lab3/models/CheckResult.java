package web.lab3.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CheckResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BigDecimal x;
    private final BigDecimal y;
    private final BigDecimal r;
    private final boolean hit;
    private final String timestamp;
    private final long executionTimeNanos;

    public CheckResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, String timestamp,
            long executionTimeNanos) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = timestamp;
        this.executionTimeNanos = executionTimeNanos;
    }

    public static CheckResult of(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, long executionTimeNanos) {
        String now = LocalDateTime.now().format(TIME_FORMATTER);
        return new CheckResult(x, y, r, hit, now, executionTimeNanos);
    }

    public BigDecimal getX() {
        return x;
    }

    public BigDecimal getY() {
        return y;
    }

    public BigDecimal getR() {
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
        return formatDecimal(x);
    }

    public String getFormattedY() {
        return formatDecimal(y);
    }

    public String getFormattedR() {
        return formatDecimal(r);
    }

    private String formatDecimal(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    public String getStatusText() {
        return hit ? "Попадание" : "Промах";
    }

    public String getStatusCssClass() {
        return hit ? "hit" : "miss";
    }
}