package runner;

import config.BenchConfig;
import core.Algorithm;
import core.ExecutorKind;
import core.Regime;
import stats.CellStats;
import stats.RunResult;
import stats.StatsUtils;

/**
 * Drives warm-up and measured runs for a single experiment cell.
 *
 * <p>A cell is identified by a triple
 * ({@link Algorithm}, {@link Regime}, {@link ExecutorKind}).
 * The runner first executes {@link BenchConfig#WARMUP_RUNS} warm-up
 * runs (discarded) to allow JIT compilation and OS-level caching to
 * stabilise, then executes {@link BenchConfig#MEASURED_RUNS} runs
 * whose durations and best values are collected into a
 * {@link CellStats} record.
 *
 * <p>Seeds are allocated from two disjoint ranges to avoid any overlap
 * between warm-up and measured seeds:
 * <ul>
 *   <li>Warm-up run {@code w}: seed = {@code BASE_SEED + w}</li>
 *   <li>Measured run {@code r}: seed = {@code BASE_SEED + 10_000 + r}</li>
 * </ul>
 */
public final class CellRunner {

    private CellRunner() {}

    /**
     * Executes all warm-up and measured runs for the specified cell and
     * returns aggregated statistics.
     *
     * @param alg   algorithm variant
     * @param regime fitness evaluation regime
     * @param exec  executor configuration
     * @param cores number of logical CPU cores reported by the JVM
     * @return {@link CellStats} computed over the measured runs only
     * @throws InterruptedException if any run is interrupted
     */
    public static CellStats run(Algorithm alg,
                                Regime regime,
                                ExecutorKind exec,
                                int cores) throws InterruptedException {
        log("Running cell: alg=" + alg + ", regime=" + regime + ", exec=" + exec);

        for (int w = 0; w < BenchConfig.WARMUP_RUNS; w++) {
            long seed = BenchConfig.BASE_SEED + w;
            RunResult rr = SingleRunRunner.run(alg, regime, exec, cores, seed);
            log(String.format("Warm-up %d/%d: seed=%d, duration=%d ms, best=%.6f",
                    w + 1, BenchConfig.WARMUP_RUNS, seed,
                    rr.durationMs(), rr.bestValue()));
        }

        double[] times = new double[BenchConfig.MEASURED_RUNS];
        double[] bests = new double[BenchConfig.MEASURED_RUNS];

        for (int r = 0; r < BenchConfig.MEASURED_RUNS; r++) {
            long seed = BenchConfig.BASE_SEED + 10_000L + r;
            RunResult rr = SingleRunRunner.run(alg, regime, exec, cores, seed);
            times[r] = rr.durationMs();
            bests[r] = rr.bestValue();
            log(String.format("Measured %d/%d: seed=%d, duration=%d ms, best=%.6f",
                    r + 1, BenchConfig.MEASURED_RUNS, seed,
                    rr.durationMs(), rr.bestValue()));
        }

        return new CellStats(StatsUtils.computeStats(times), StatsUtils.computeStats(bests));
    }

    private static void log(String msg) {
        System.out.printf("[%s] %s%n", java.time.LocalTime.now(), msg);
    }
}
