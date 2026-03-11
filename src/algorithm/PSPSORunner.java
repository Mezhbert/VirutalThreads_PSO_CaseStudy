package algorithm;

import config.BenchConfig;
import core.GlobalBest;
import core.Particle;
import core.Regime;
import fitness.FitnessEvaluator;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;

/**
 * Parallel Synchronous PSO (PSPSO) runner.
 *
 * <h2>Execution scheme</h2>
 * <p>Each of the {@link BenchConfig#ITERATIONS} iterations proceeds
 * in two strictly separated phases:
 * <ol>
 *   <li><b>Parallel evaluation phase.</b>
 *       One task per particle is submitted to the executor.  Each task
 *       evaluates the fitness of its particle, updates the particle's
 *       personal best, and updates the global best.  A
 *       {@link CountDownLatch} is used as a barrier: the main thread
 *       blocks on {@link CountDownLatch#await()} until every task in the
 *       current iteration has completed.</li>
 *   <li><b>Sequential update phase.</b>
 *       After the barrier is lifted the main thread sequentially updates
 *       velocity and position for all particles using the
 *       {@link #updateVelocityAndPosition} helper.</li>
 * </ol>
 *
 * <h2>Determinism</h2>
 * <p>Because all velocity/position updates happen sequentially after the
 * barrier, and each particle uses its own fixed-seed RNG, the PSPSO
 * trajectory is fully deterministic for a given run seed regardless of
 * the executor type or thread scheduling.
 */
public final class PSPSORunner {

    private PSPSORunner() {}

    /**
     * Runs the synchronous PSO for {@link BenchConfig#ITERATIONS}
     * iterations on the supplied swarm.
     *
     * @param swarm      array of initialised particles
     * @param globalBest shared global-best state (thread-safe)
     * @param executor   executor used for parallel evaluation tasks
     * @param regime     fitness evaluation regime
     * @throws InterruptedException if the waiting thread is interrupted
     */
    public static void run(Particle[] swarm,
                           GlobalBest globalBest,
                           ExecutorService executor,
                           Regime regime) throws InterruptedException {
        for (int iter = 0; iter < BenchConfig.ITERATIONS; iter++) {
            CountDownLatch evalLatch = new CountDownLatch(swarm.length);

            for (Particle p : swarm) {
                executor.submit(() -> {
                    try {
                        double fitness = FitnessEvaluator.evaluate(p, regime);

                        if (fitness < p.bestValue) {
                            p.bestValue = fitness;
                            System.arraycopy(p.position, 0, p.bestPosition, 0, p.position.length);
                        }

                        globalBest.updateIfBetter(fitness, p.position);
                    } finally {
                        evalLatch.countDown();
                    }
                });
            }

            evalLatch.await();

            for (Particle p : swarm) {
                updateVelocityAndPosition(p, globalBest);
            }
        }
    }

    /**
     * Updates the velocity and position of a single particle using the
     * standard PSO equations with inertia weight.
     *
     * <p>Both velocity clamping ({@code |v_d| ≤ V_MAX}) and position
     * projection ({@code x_d ∈ [X_MIN, X_MAX]}) are applied after the
     * update.  The random coefficients r₁ and r₂ are drawn from the
     * particle's private RNG.
     *
     * @param p          particle to update
     * @param globalBest source of the current global best position
     */
    private static void updateVelocityAndPosition(Particle p, GlobalBest globalBest) {
        double[] gBest = globalBest.getPositionSnapshotOrNull();
        if (gBest == null) return;

        for (int d = 0; d < p.position.length; d++) {
            double r1 = p.rng.nextDouble();
            double r2 = p.rng.nextDouble();

            double cognitive = BenchConfig.C1 * r1 * (p.bestPosition[d] - p.position[d]);
            double social    = BenchConfig.C2 * r2 * (gBest[d] - p.position[d]);
            double v = BenchConfig.W * p.velocity[d] + cognitive + social;

            if (v >  BenchConfig.V_MAX) v =  BenchConfig.V_MAX;
            if (v < -BenchConfig.V_MAX) v = -BenchConfig.V_MAX;
            p.velocity[d] = v;

            double x = p.position[d] + v;
            if (x > BenchConfig.X_MAX) x = BenchConfig.X_MAX;
            if (x < BenchConfig.X_MIN) x = BenchConfig.X_MIN;
            p.position[d] = x;
        }
    }
}
