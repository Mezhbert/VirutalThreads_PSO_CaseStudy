package core;

/**
 * Enumerates the three {@link java.util.concurrent.ExecutorService}
 * configurations compared in the experiment.
 *
 * <ul>
 *   <li>{@link #FIXED_POOL} – {@code Executors.newFixedThreadPool(cores)}.
 *       A bounded pool of platform threads equal to the number of logical
 *       CPU cores.  Blocking tasks hold their carrier thread for the
 *       entire duration of the block.</li>
 *   <li>{@link #WORK_STEALING} – {@code Executors.newWorkStealingPool(cores)}.
 *       A {@link java.util.concurrent.ForkJoinPool}-backed pool that uses
 *       work-stealing to keep all available cores busy.  Like
 *       {@code FIXED_POOL}, blocking tasks occupy a platform thread.</li>
 *   <li>{@link #VIRTUAL_PER_TASK} –
 *       {@code Executors.newVirtualThreadPerTaskExecutor()}.
 *       A new virtual thread is created for every submitted task.
 *       When a virtual thread blocks (e.g. on {@code Thread.sleep}), it
 *       is unmounted from its carrier platform thread, which can then
 *       execute other virtual threads.  This enables high concurrency
 *       with a small number of platform threads.</li>
 * </ul>
 */
public enum ExecutorKind {
    FIXED_POOL,
    WORK_STEALING,
    VIRTUAL_PER_TASK
}
