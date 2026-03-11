package core;

/**
 * Identifies the PSO execution scheme used in an experiment cell.
 *
 * <ul>
 *   <li>{@link #PSPSO_SYNC_BARRIER} – <em>Parallel Synchronous PSO</em>.
 *       All particles are evaluated concurrently within each iteration;
 *       a barrier ensures that velocity and position updates happen only
 *       after every particle in the current iteration has been evaluated.</li>
 *   <li>{@link #PAPSO_ASYNC_NO_BARRIER} – <em>Parallel Asynchronous PSO</em>.
 *       Each particle is assigned an independent chain of tasks
 *       (one task per iteration). There is no global barrier: particles
 *       proceed at their own pace and the global best is updated as soon
 *       as any task completes, regardless of the progress of other particles.</li>
 * </ul>
 *
 * <p><b>Trajectory note:</b> PSPSO and PAPSO are not expected to produce
 * identical optimisation trajectories even with identical seeds, because
 * the order in which the global best is updated differs by design.
 */
public enum Algorithm {
    PSPSO_SYNC_BARRIER,
    PAPSO_ASYNC_NO_BARRIER
}
