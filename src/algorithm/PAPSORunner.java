package algorithm;

import config.BenchConfig;
import core.GlobalBest;
import core.Particle;
import core.Regime;
import fitness.FitnessEvaluator;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;

/**
 * Parallel Asynchronous PSO (PAPSO) runner.
 *
 * <h2>Execution scheme</h2>
 * <p>Each particle is assigned an independent chain of
 * {@link BenchConfig#ITERATIONS} tasks. A task for particle {@code i}
 * at iteration {@code k}:
 * <ol>
 *   <li>Evaluates the fitness of particle {@code i}.</li>
 *   <li>Updates the personal best of particle {@code i}.</li>
 *   <li>Updates the global best.</li>
 *   <li>Updates velocity and position of particle {@code i}.</li>
 *   <li>If {@code k + 1 < ITERATIONS}, submits the next task in the chain.</li>
 *   <li>Counts down the completion latch.</li>
 * </ol>
 *
 * <p>There is no global barrier between iterations. All {@code N} chains
 * run concurrently and progress at the rate permitted by the executor.
 * A single {@link CountDownLatch} with count
 * {@code SWARM_SIZE * ITERATIONS} detects overall completion.
 *
 * <h2>Non-determinism</h2>
 * <p>The order in which tasks complete — and therefore the sequence of
 * global-best updates — depends on the executor's scheduling policy.
 * Consequently the optimisation trajectory of PAPSO may differ between
 * executor types, which is expected and discussed in the paper.
 *
 * <h2>Personal best safety</h2>
 * <p>Each particle's task chain is strictly sequential: the next task is
 * submitted before {@code countDown} but only from within the current
 * task's body, so at most one task per particle is in flight at any time.
 * Personal best fields ({@code bestValue}, {@code bestPosition}) are
 * therefore accessed by only one thread at a time per particle.
 */
public final class PAPSORunner {

    private PAPSORunner() {}

    /**
     * Runs the asynchronous PSO until every particle has completed
     * {@link BenchConfig#ITERATIONS} iterations.
     *
     * @param swarm      array of initialised particles
     * @param globalBest shared global-best state (thread-safe)
     * @param executor   executor used for asynchronous task chains
     * @param regime     fitness evaluation regime
     * @throws InterruptedException if the waiting thread is interrupted
     */
    public static void run(Particle[] swarm,
                           GlobalBest globalBest,
                           ExecutorService executor,
                           Regime regime) throws InterruptedException {
        int totalEvaluations = swarm.length * BenchConfig.ITERATIONS;
        CountDownLatch done = new CountDownLatch(totalEvaluations);

        for (Particle particle : swarm) {
            submitChain(executor, particle, globalBest, regime, 0, done);
        }

        done.await();
    }

    /**
     * Submits one task in the chain for the given particle and iteration.
     *
     * <p>The next task in the chain is submitted before
     * {@link CountDownLatch#countDown()} so that the executor always has
     * work available and the latch only reaches zero after all tasks —
     * including the final iteration — have fully completed.
     *
     * @param executor   target executor
     * @param p          particle that owns this task chain
     * @param globalBest shared global-best state
     * @param regime     fitness evaluation regime
     * @param iteration  zero-based iteration index for this task
     * @param done       completion latch for the entire run
     */
    private static void submitChain(ExecutorService executor,
                                    Particle p,
                                    GlobalBest globalBest,
                                    Regime regime,
                                    int iteration,
                                    CountDownLatch done) {
        executor.submit(() -> {
            try {
                double fitness = FitnessEvaluator.evaluate(p, regime);

                if (fitness < p.bestValue) {
                    p.bestValue = fitness;
                    System.arraycopy(p.position, 0, p.bestPosition, 0, p.position.length);
                }

                globalBest.updateIfBetter(fitness, p.position);
                updateVelocityAndPosition(p, globalBest);

                if (iteration + 1 < BenchConfig.ITERATIONS) {
                    submitChain(executor, p, globalBest, regime, iteration + 1, done);
                }
            } finally {
                done.countDown();
            }
        });
    }

    /**
     * Updates the velocity and position of a particle using the PSO
     * motion equations with per-particle deterministic random coefficients.
     *
     * <p>Applies velocity clamping ({@code |v_d| ≤ V_MAX}) and position
     * projection ({@code x_d ∈ [X_MIN, X_MAX]}) after the update.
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
