package stats;

/**
 * Utility class for computing descriptive statistics over
 * {@code double[]} samples.
 */
public final class StatsUtils {

    private StatsUtils() {}

    /**
     * Computes mean, population standard deviation, minimum, and maximum
     * for the given sample array.
     *
     * <p>Population variance (divided by {@code n}) rather than sample
     * variance (divided by {@code n−1}) is used to keep the estimator
     * consistent across configurations with identical sample sizes.
     *
     * @param values non-empty array of observations
     * @return {@link Stats} record with the four summary statistics
     * @throws IllegalArgumentException if {@code values} is empty
     */
    public static Stats computeStats(double[] values) {
        if (values.length == 0) throw new IllegalArgumentException("Empty sample");

        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        double sum = 0.0;

        for (double v : values) {
            if (v < min) min = v;
            if (v > max) max = v;
            sum += v;
        }
        double mean = sum / values.length;

        double var = 0.0;
        for (double v : values) {
            double diff = v - mean;
            var += diff * diff;
        }
        var /= values.length;

        return new Stats(mean, Math.sqrt(var), min, max);
    }
}
