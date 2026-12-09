package web.lab3.models;

import java.math.BigDecimal;
import java.util.List;

public record ParsedCoordinates(List<BigDecimal> xValues, BigDecimal y, BigDecimal r) {
}