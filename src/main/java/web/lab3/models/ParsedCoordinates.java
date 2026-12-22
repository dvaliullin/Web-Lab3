package web.lab3.models;

import java.util.List;

public record ParsedCoordinates(List<Double> xValues, double y, double r) {
}