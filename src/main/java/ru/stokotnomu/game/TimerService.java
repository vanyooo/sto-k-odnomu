package ru.stokotnomu.game;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongConsumer;

/** Таймер раунда, не зависящий от JavaFX и пригодный для тестирования. */
public final class TimerService implements AutoCloseable {
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "game-timer");
        thread.setDaemon(true);
        return thread;
    });
    private ScheduledFuture<?> task;

    public synchronized void start(Duration duration, LongConsumer onTick, Runnable onComplete) {
        if (duration.isNegative() || duration.isZero()) throw new IllegalArgumentException("Длительность должна быть положительной");
        stop();
        AtomicLong remaining = new AtomicLong(duration.toSeconds());
        onTick.accept(remaining.get());
        task = executor.scheduleAtFixedRate(() -> {
            long seconds = remaining.decrementAndGet();
            if (seconds <= 0) {
                stop();
                onComplete.run();
            } else {
                onTick.accept(seconds);
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        if (task != null) {
            task.cancel(false);
            task = null;
        }
    }

    @Override public void close() {
        stop();
        executor.shutdownNow();
    }
}
