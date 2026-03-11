package fitness;

import config.BenchConfig;
import core.Particle;
import core.Regime;

/**
 * Computes the fitness of a particle's current position.
 *
 * <h2>Objective function</h2>
 * <p>The base objective is the <em>Rastrigin function</em>:
 * <pre>
 *   f_ras(x) = A·D + Σ (x_d² − A·cos(2π x_d)),   A = 10
 * </pre>
 * A synthetic CPU-bound term is added:
 * <pre>
 *   f(x) = f_ras(x) + ε · w(x),   ε = 1e-9
 * </pre>
 * where {@code w(x)} is a fixed-length trigonometric loop
 * ({@link BenchConfig#CPU_WORK} iterations).  The coefficient
 * {@code ε} is chosen so that the synthetic term does not materially
 * affect the numerical value of {@code f(x)}.
 *
 * <h2>Blocking regime</h2>
 * <p>When {@code regime == MIXED_BLOCKING} a per-particle deterministic
 * delay is sampled from a bounded exponential distribution and
 * realised via {@link Thread#sleep}.  The delay is drawn using the
 * particle's own {@link java.util.SplittableRandom} instance, ensuring
 * that blocking durations are reproducible for a fixed seed and that
 * no RNG contention occurs between concurrent tasks.
 *
 * <p>The sampling formula is:
 * <pre>
 *   T_delay = min(⌊−ln(1−u) · μ⌋, T_max),   u ~ U(0,1)
 * </pre>
 * with {@code μ = BLOCKING_MEAN_MS}, {@code T_max = BLOCKING_MAX_MS}.
 */
public final class FitnessEvaluator {

    private FitnessEvaluator() {}

    /**
     * Evaluates the fitness of {@code particle} at its current position
     * under the given {@code regime}.
     *
     * <p>This method is safe to call concurrently for different particles;
     * it reads only the particle's own fields and RNG.
     *
     * @param particle the particle to evaluate (position must be in-bounds)
     * @param regime   {@code PURE_CPU} for CPU-only work;
     *                 {@code MIXED_BLOCKING} adds a random sleep
     * @return fitness value (lower is better; global minimum is 0)
     */
    public static double evaluate(Particle particle, Regime regime) {
        final double A = 10.0;
        double sum = 0.0;
        for (int i = 0; i < particle.position.length; i++) {
            double x = particle.position[i];
            sum += x * x - A * Math.cos(2.0 * Math.PI * x);
        }
        double value = A * particle.position.length + sum;

        // Synthetic CPU workload
        double acc = 0.0;
        for (int i = 0; i < BenchConfig.CPU_WORK; i++) {
            acc += Math.sin(i * 0.001) * Math.cos(i * 0.0007);
        }
        value += 1e-9 * acc;

        // Optional blocking
        if (regime == Regime.MIXED_BLOCKING) {
            long delay = sampleBlockingDelayMs(particle);
            try {
                Thread.sleep(delay);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        return value;
    }

    /**
     * Samples a bounded exponential delay in milliseconds using the
     * particle's private RNG.
     *
     * @param particle source of the per-particle deterministic RNG
     * @return non-negative delay in milliseconds,
     *         clamped to {@link BenchConfig#BLOCKING_MAX_MS}
     */
    private static long sampleBlockingDelayMs(Particle particle) {
        double u = particle.rng.nextDouble();
        double exp = -Math.log(1.0 - u) * BenchConfig.BLOCKING_MEAN_MS;
        return Math.max(0L, (long) Math.min(exp, BenchConfig.BLOCKING_MAX_MS));
    }
}
