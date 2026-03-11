package core;

import config.BenchConfig;

import java.util.SplittableRandom;

/**
 * Represents a single particle in the PSO swarm.
 *
 * <p>Each particle owns an independent {@link SplittableRandom} instance
 * seeded deterministically from a shared seed source at construction time.
 * This RNG is used exclusively by tasks that belong to this particle
 * (for r₁/r₂ in velocity updates and for blocking-delay sampling),
 * so there is no inter-particle RNG contention and results are
 * reproducible for a fixed run seed.
 *
 * <p>The {@code position} and {@code velocity} arrays are mutated in-place
 * during the optimisation loop and must not be shared across particles.
 * The {@code bestPosition} array is updated under the same task that
 * owns this particle; no external synchronisation is needed for personal
 * best tracking.
 */
public final class Particle {

    /** Zero-based index in the swarm; used only for logging / debugging. */
    public final int id;

    /** Current position vector in ℝ^D. */
    public final double[] position;

    /** Current velocity vector in ℝ^D. */
    public final double[] velocity;

    /** Personal best position found so far. */
    public final double[] bestPosition;

    /** Fitness value at {@code bestPosition}; initialised to {@code +∞}. */
    public double bestValue;

    /**
     * Particle-private pseudo-random number generator.
     * Seeded once at construction; never shared with other particles.
     */
    public final SplittableRandom rng;

    /**
     * Constructs and randomly initialises a particle.
     *
     * <p>The particle's own RNG is obtained by calling
     * {@link SplittableRandom#nextLong()} on {@code rngSeedSource},
     * which must be a deterministic, pre-seeded source controlled by
     * the caller (typically one source per run).
     *
     * <p>Initial positions are drawn uniformly from
     * {@code [X_MIN, X_MAX]^D}; initial velocities are drawn uniformly
     * from {@code [-V_MAX, V_MAX]^D}.
     *
     * @param id            zero-based particle index
     * @param dim           dimensionality of the search space
     * @param rngSeedSource shared seed source; consumed once per particle
     */
    public Particle(int id, int dim, SplittableRandom rngSeedSource) {
        this.id = id;
        this.rng = new SplittableRandom(rngSeedSource.nextLong());
        this.position = new double[dim];
        this.velocity = new double[dim];
        this.bestPosition = new double[dim];

        for (int i = 0; i < dim; i++) {
            position[i] = BenchConfig.X_MIN
                    + (BenchConfig.X_MAX - BenchConfig.X_MIN) * rng.nextDouble();
            velocity[i] = (rng.nextDouble() * 2 - 1) * BenchConfig.V_MAX;
            bestPosition[i] = position[i];
        }
        bestValue = Double.POSITIVE_INFINITY;
    }
}
