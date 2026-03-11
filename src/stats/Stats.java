package stats;

/**
 * Immutable summary statistics for a sample of {@code double} values.
 *
 * <p>Population variance (divided by {@code n}) is used throughout the
 * experiment for consistency across configurations.
 *
 * @param mean arithmetic mean of the sample
 * @param std  population standard deviation ({@code sqrt(variance)})
 * @param min  minimum observed value
 * @param max  maximum observed value
 */
public record Stats(double mean, double std, double min, double max) {}
