package runner;

import algorithm.PAPSORunner;
import algorithm.PSPSORunner;
import config.BenchConfig;
import core.*;
import stats.RunResult;

import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Executes a single PSO run for a given combination of algorithm, regime,
 * executor type, and random seed.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Creates and configures the {@link ExecutorService}.</li>
 *   <li>Seeds and initialises the swarm of {@link Particle} objects.</li>
 *   <li>Delegates execution to {@link PSPSORunner} or {@link PAPSORunner}.</li>
 *   <li>Measures wall-clock duration with a monotonic nanosecond timer.</li>
 *   <li>Shuts down the executor gracefully after the run completes.</li>
 * </ul>
 */
public final class SingleRunRunner {

    private SingleRunRunner() {}

    /**
     * Performs one complete PSO run and returns its result.
     *
     * @param alg     algorithm to use
     * @param regime  fitness evaluation regime
     * @param exec    executor configuration
     * @param cores   number of logical CPU cores (used by bounded pools)
     * @param runSeed seed for per-particle RNG initialisation
     * @return {@link RunResult} containing wall-clock duration and best fitness
     * @throws InterruptedException if the calling thread is interrupted
     */
    public static RunResult run(Algorithm alg,
                                Regime regime,
                                ExecutorKind exec,
                                int cores,
                                long runSeed) throws InterruptedException {
        ExecutorService executor = createExecutor(exec, cores);
        try {
            GlobalBest globalBest = new GlobalBest();
            SplittableRandom seedSource = new SplittableRandom(runSeed);

            Particle[] swarm = new Particle[BenchConfig.SWARM_SIZE];
            for (int i = 0; i < BenchConfig.SWARM_SIZE; i++) {
                swarm[i] = new Particle(i, BenchConfig.DIM, seedSource);
            }

            long start = System.nanoTime();

            switch (alg) {
                case PSPSO_SYNC_BARRIER     -> PSPSORunner.run(swarm, globalBest, executor, regime);
                case PAPSO_ASYNC_NO_BARRIER -> PAPSORunner.run(swarm, globalBest, executor, regime);
                default -> throw new IllegalStateException("Unknown algorithm: " + alg);
            }

            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            return new RunResult(durationMs, globalBest.getValue());

        } finally {
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
        }
    }

    /**
     * Instantiates the {@link ExecutorService} for the requested kind.
     *
     * @param kind  executor type
     * @param cores number of logical CPU cores (used by bounded executors)
     * @return a freshly created, running executor service
     */
    private static ExecutorService createExecutor(ExecutorKind kind, int cores) {
        return switch (kind) {
            case FIXED_POOL       -> Executors.newFixedThreadPool(cores);
            case WORK_STEALING    -> Executors.newWorkStealingPool(cores);
            case VIRTUAL_PER_TASK -> Executors.newVirtualThreadPerTaskExecutor();
        };
    }
}
