package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;


import java.time.Duration;
import java.util.List;

@FunctionalInterface
public interface GameTasksScheduler {

    void schedule(List<Task> tasks);

    default void schedule(Task task) {
        schedule(List.of(task));
    }

    record Task(Duration delay, Runnable action) {
    }
}
