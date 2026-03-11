import core.Algorithm;
import core.ExecutorKind;
import core.Regime;
import config.BenchConfig;
import output.TablePrinter;
import runner.CellRunner;
import stats.CellStats;

/**
 * Entry point for Case Study: PSPSO vs PAPSO under heterogeneous
 * evaluation times.
 *
 * <h2>Purpose</h2>
 * <p>Quantitatively compare the wall-clock execution time of two parallel
 * PSO schemes (synchronous and asynchronous) across three Java executor
 * types and two fitness evaluation regimes.
 *
 * <h2>Experiment matrix</h2>
 * <pre>
 *   Algorithms : PSPSO_SYNC_BARRIER, PAPSO_ASYNC_NO_BARRIER
 *   Regimes    : PURE_CPU, MIXED_BLOCKING
 *   Executors  : FIXED_POOL, WORK_STEALING, VIRTUAL_PER_TASK
 * </pre>
 * Each cell of the 2×2×3 grid is evaluated with
 * {@link BenchConfig#WARMUP_RUNS} discarded warm-up runs followed
 * by {@link BenchConfig#MEASURED_RUNS} measured runs.
 *
 * <h2>Output</h2>
 * <p>Per-cell progress is printed to {@code stdout} with timestamps.
 * After all cells complete, two formatted tables are printed for each
 * regime: one for wall-clock time and one for best-value trajectory
 * indicators.
 *
 * <h2>Reproducibility</h2>
 * <p>Each run uses a deterministic seed derived from
 * {@link BenchConfig#BASE_SEED}.  Per-particle
 * {@link java.util.SplittableRandom} instances ensure that results are
 * reproducible within the PSPSO scheme; PAPSO results may vary between
 * executor types due to scheduling-dependent update ordering.
 *
 * @see algorithm.PSPSORunner
 * @see algorithm.PAPSORunner
 */
public class RunCaseStudy {

    /** Timestamp-prefixed logger used throughout the experiment. */
    static void log(String msg) {
        System.out.printf("[%s] %s%n", java.time.LocalTime.now(), msg);
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (not used)
     * @throws Exception if any run is interrupted or an executor fails
     */
    public static void main(String[] args) throws Exception {
        printBanner();

        int cores = Runtime.getRuntime().availableProcessors();
        log("Detected logical cores: " + cores);

        CellStats[][][] grid =
                new CellStats[Algorithm.values().length]
                             [Regime.values().length]
                             [ExecutorKind.values().length];

        for (Algorithm alg : Algorithm.values()) {
            System.out.println();
            log("=== Algorithm: " + alg + " ===");

            for (Regime regime : Regime.values()) {
                System.out.println();
                log("Regime: " + regime);

                for (ExecutorKind exec : ExecutorKind.values()) {
                    CellStats cs = CellRunner.run(alg, regime, exec, cores);
                    grid[alg.ordinal()][regime.ordinal()][exec.ordinal()] = cs;

                    log(String.format(
                            "Cell done: alg=%s, regime=%s, exec=%s | " +
                            "time(mean=%.2f,std=%.2f,min=%.2f,max=%.2f) ms | " +
                            "best(mean=%.6f,std=%.6f,min=%.6f,max=%.6f)",
                            alg, regime, exec,
                            cs.timeMs().mean(), cs.timeMs().std(),
                            cs.timeMs().min(),  cs.timeMs().max(),
                            cs.best().mean(),   cs.best().std(),
                            cs.best().min(),    cs.best().max()));
                }
            }
        }

        TablePrinter.printFinalTables(grid);
    }

    private static void printBanner() {
        System.out.println("=== Case Study (final): PSPSO vs PAPSO under heterogeneous evaluation times ===");
        System.out.println("  Algorithms:");
        System.out.println("    PSPSO_SYNC_BARRIER       : synchronous PSO with per-iteration barrier.");
        System.out.println("    PAPSO_ASYNC_NO_BARRIER   : asynchronous PSO (no global barrier).");
        System.out.println("  Regimes:");
        System.out.println("    PURE_CPU                 : constant evaluation cost.");
        System.out.println("    MIXED_BLOCKING           : bounded exponential sleep (mean="
                + BenchConfig.BLOCKING_MEAN_MS + " ms, max=" + BenchConfig.BLOCKING_MAX_MS + " ms).");
        System.out.println("  Executors: FIXED_POOL, WORK_STEALING, VIRTUAL_PER_TASK.");
        System.out.println("  Protocol : ITERATIONS=" + BenchConfig.ITERATIONS
                + ", N=" + BenchConfig.SWARM_SIZE
                + ", warmup=" + BenchConfig.WARMUP_RUNS
                + ", measured=" + BenchConfig.MEASURED_RUNS + ".");
        System.out.println("  Note: PSPSO and PAPSO trajectories differ by design.");
        System.out.println();
    }
}
