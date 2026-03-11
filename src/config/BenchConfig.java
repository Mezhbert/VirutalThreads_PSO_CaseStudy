package config;

/**
 * Central configuration for Case study: PSPSO vs PAPSO
 * under heterogeneous evaluation times.
 *
 * <p>All tuneable parameters are gathered here so that any experiment
 * variant can be reproduced by changing a single file without touching
 * algorithmic code.
 *
 * <p><b>PSO topology:</b> global best (fully connected neighbourhood).
 *
 * <p><b>Search space:</b> Rastrigin function on
 * {@code [X_MIN, X_MAX]^DIM}.
 */
public final class BenchConfig {

    private BenchConfig() {}

    // ── Problem dimensions ───────────────────────────────────────────────

    /** Number of dimensions of the search space. */
    public static final int DIM = 30;

    /** Number of particles in the swarm. */
    public static final int SWARM_SIZE = 1000;

    /** Number of PSO iterations per run. */
    public static final int ITERATIONS = 50;

    // ── Benchmark protocol ───────────────────────────────────────────────

    /** Number of warm-up runs discarded before measurement. */
    public static final int WARMUP_RUNS = 5;

    /** Number of measured runs used for statistics. */
    public static final int MEASURED_RUNS = 30;

    /**
     * Base seed for per-run RNG initialisation.
     * Warm-up run {@code w} uses seed {@code BASE_SEED + w};
     * measured run {@code r} uses seed {@code BASE_SEED + 10_000 + r}.
     */
    public static final long BASE_SEED = 123456789L;

    // ── PSO hyper-parameters ─────────────────────────────────────────────

    /** Inertia weight ω. */
    public static final double W = 0.7;

    /** Cognitive acceleration coefficient c₁. */
    public static final double C1 = 1.4;

    /** Social acceleration coefficient c₂. */
    public static final double C2 = 1.4;

    /** Lower bound of the search domain per dimension. */
    public static final double X_MIN = -5.12;

    /** Upper bound of the search domain per dimension. */
    public static final double X_MAX = 5.12;

    /**
     * Per-dimension velocity clamp:
     * {@code V_MAX = 0.2 * (X_MAX - X_MIN)}.
     */
    public static final double V_MAX = (X_MAX - X_MIN) * 0.2;

    // ── Fitness evaluation ───────────────────────────────────────────────

    /**
     * Number of synthetic trigonometric iterations added to every
     * fitness call to model a constant CPU-bound workload.
     * The numerical contribution is scaled by {@code 1e-9} so that it
     * does not affect the Rastrigin value in a meaningful way.
     */
    public static final int CPU_WORK = 2_000;

    // ── Blocking regime ──────────────────────────────────────────────────

    /**
     * Mean delay (ms) for the bounded-exponential blocking distribution
     * used in {@code MIXED_BLOCKING} regime.
     */
    public static final long BLOCKING_MEAN_MS = 2L;

    /**
     * Hard upper bound (ms) on the sampled blocking delay.
     * Delay is drawn as {@code min(⌊-ln(1-u)·μ⌋, T_MAX)},
     * {@code u ~ U(0,1)}, {@code μ = BLOCKING_MEAN_MS}.
     */
    public static final long BLOCKING_MAX_MS = 10L;
}
