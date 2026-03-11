package stats;

/**
 * Captures the outcome of a single PSO run.
 *
 * @param durationMs wall-clock duration of the run in milliseconds,
 *                   measured with the JVM's monotonic nanosecond timer
 * @param bestValue  global best fitness value found during the run
 *                   ({@code GlobalBest.getValue()} after the run completes)
 */
public record RunResult(long durationMs, double bestValue) {}
