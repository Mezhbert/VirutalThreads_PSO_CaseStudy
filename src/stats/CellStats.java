package stats;

/**
 * Aggregated statistics for one experiment cell, computed over
 * {@link config.BenchConfig#MEASURED_RUNS} runs.
 *
 * <p>An <em>experiment cell</em> is the unique combination of
 * ({@link core.Algorithm}, {@link core.Regime},
 * {@link core.ExecutorKind}).
 *
 * @param timeMs {@link Stats} over per-run wall-clock durations (ms);
 *               the primary performance metric
 * @param best   {@link Stats} over per-run global best fitness values;
 *               reported as a sanity / trajectory indicator only,
 *               not as a performance metric
 */
public record CellStats(Stats timeMs, Stats best) {}
