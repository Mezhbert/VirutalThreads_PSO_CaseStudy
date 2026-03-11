package output;

import core.Algorithm;
import core.ExecutorKind;
import core.Regime;
import stats.CellStats;

/**
 * Formats and prints the final result tables to standard output.
 *
 * <p>Two table pairs are produced—one for each {@link Regime}:
 * <ol>
 *   <li><b>Time table</b> – mean, std, min, max of wall-clock duration
 *       (ms) across {@link config.ExperimentConfig#MEASURED_RUNS}
 *       runs.  This is the primary performance metric.</li>
 *   <li><b>Best-value table</b> – mean, std, min, max of the global best
 *       fitness value at the end of each run.  Reported as an
 *       optimisation-trajectory indicator only; not used to compare
 *       executor performance.</li>
 * </ol>
 *
 * <p>Columns correspond to executor kinds; rows correspond to algorithm
 * variants and statistics.
 */
public final class TablePrinter {

    private TablePrinter() {}

    /**
     * Prints all result tables for both regimes.
     *
     * @param grid three-dimensional array indexed by
     *             {@code [alg.ordinal()][regime.ordinal()][exec.ordinal()]}
     */
    public static void printFinalTables(CellStats[][][] grid) {
        for (Regime regime : Regime.values()) {
            System.out.println();
            System.out.println("=== Final table: regime=" + regime + " (measured runs only) ===");
            printTimeTable(grid, regime);
            System.out.println();
            System.out.println("Best-value sanity table (not a performance metric): regime=" + regime);
            printBestTable(grid, regime);
        }
    }

    // ── Time table ───────────────────────────────────────────────────────

    private static void printTimeTable(CellStats[][][] grid, Regime regime) {
        String header = buildHeader();
        String sep = "-".repeat(header.length());
        System.out.println(sep);
        System.out.println(header);
        System.out.println(sep);

        for (Algorithm alg : Algorithm.values()) {
            printRow(grid, regime, alg, "mean(ms)", c -> c.timeMs().mean());
            printRow(grid, regime, alg, "std(ms)",  c -> c.timeMs().std());
            printRow(grid, regime, alg, "min(ms)",  c -> c.timeMs().min());
            printRow(grid, regime, alg, "max(ms)",  c -> c.timeMs().max());
            System.out.println(sep);
        }
    }

    // ── Best-value table ─────────────────────────────────────────────────

    private static void printBestTable(CellStats[][][] grid, Regime regime) {
        String header = buildHeader();
        String sep = "-".repeat(header.length());
        System.out.println(sep);
        System.out.println(header);
        System.out.println(sep);

        for (Algorithm alg : Algorithm.values()) {
            printRow(grid, regime, alg, "mean(best)", c -> c.best().mean());
            printRow(grid, regime, alg, "std(best)",  c -> c.best().std());
            printRow(grid, regime, alg, "min(best)",  c -> c.best().min());
            printRow(grid, regime, alg, "max(best)",  c -> c.best().max());
            System.out.println(sep);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private static String buildHeader() {
        return String.format("%-26s | %-18s | %-18s | %-18s",
                "Algorithm / metric", "FIXED_POOL", "WORK_STEALING", "VIRTUAL_PER_TASK");
    }

    @FunctionalInterface
    private interface CellExtractor {
        double get(CellStats cell);
    }

    private static void printRow(CellStats[][][] grid,
                                 Regime regime,
                                 Algorithm alg,
                                 String metric,
                                 CellExtractor extractor) {
        StringBuilder sb = new StringBuilder(
                String.format("%-26s |", alg + " " + metric));
        for (ExecutorKind exec : ExecutorKind.values()) {
            CellStats cell = grid[alg.ordinal()][regime.ordinal()][exec.ordinal()];
            sb.append(String.format(" %-18.6f |", extractor.get(cell)));
        }
        System.out.println(sb);
    }
}
