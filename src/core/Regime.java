package core;

/**
 * Characterises the computational profile of the fitness evaluation.
 *
 * <ul>
 *   <li>{@link #PURE_CPU} – every evaluation performs a fixed amount of
 *       CPU work (trigonometric loop) with no blocking.  The workload is
 *       CPU-bound and homogeneous across particles and iterations.</li>
 *   <li>{@link #MIXED_BLOCKING} – in addition to the CPU work, each
 *       evaluation sleeps for a randomly sampled delay drawn from a
 *       bounded exponential distribution.  This models an I/O-bound-like
 *       workload with heterogeneous, per-call waiting times.</li>
 * </ul>
 *
 * <p>The blocking delay in {@code MIXED_BLOCKING} is <em>not</em> a model
 * of real network or disk I/O; it is a controlled synthetic stall that
 * allows the experiment to study how different executor types handle tasks
 * that block their carrier thread.
 */
public enum Regime {
    PURE_CPU,
    MIXED_BLOCKING
}
