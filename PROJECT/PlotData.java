import java.util.List;

/**
 * A record to store the X (time) and Y (voltage) coordinates for plotting.
 */
public record PlotData(List<Double> x, List<Double> y) {
    // This is a complete class. 'record' auto-generates
    // constructor, getters (x() and y()), equals(), hashCode(), and toString().
}