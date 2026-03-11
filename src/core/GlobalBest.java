package core;

import java.util.Arrays;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe container for the swarm's global best solution.
 *
 * <p>Uses a {@link ReentrantReadWriteLock}: multiple threads may read
 * concurrently, while writes are exclusive. The position array is always
 * defensively copied on write, so callers may freely mutate their own
 * arrays after calling {@link #updateIfBetter}.
 */
public final class GlobalBest {

    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    /** Best fitness value seen so far; {@code +∞} until first update. */
    private double value = Double.POSITIVE_INFINITY;

    /**
     * Immutable snapshot of the position that achieved {@code value}.
     * {@code null} until the first successful update.
     */
    private double[] positionRef = null;

    /**
     * Updates the global best if {@code candidateValue} is strictly
     * better than the current best.
     *
     * <p>A defensive copy of {@code candidatePos} is stored, so the
     * caller may continue mutating the array after this call returns.
     *
     * @param candidateValue fitness value of the candidate solution
     * @param candidatePos   position vector of the candidate solution
     */
    public void updateIfBetter(double candidateValue, double[] candidatePos) {
        lock.writeLock().lock();
        try {
            if (candidateValue < value) {
                value = candidateValue;
                positionRef = Arrays.copyOf(candidatePos, candidatePos.length);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Returns the current best fitness value.
     *
     * @return best fitness value, or {@code +∞} if no update has occurred yet
     */
    public double getValue() {
        lock.readLock().lock();
        try {
            return value;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Returns a reference to the published position array of the current
     * best solution, or {@code null} if no update has occurred yet.
     *
     * <p>The returned array must <em>not</em> be modified by the caller.
     *
     * @return immutable position snapshot, or {@code null}
     */
    public double[] getPositionSnapshotOrNull() {
        lock.readLock().lock();
        try {
            return positionRef;
        } finally {
            lock.readLock().unlock();
        }
    }
}
