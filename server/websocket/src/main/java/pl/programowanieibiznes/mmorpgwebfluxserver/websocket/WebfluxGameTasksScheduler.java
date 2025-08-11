package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.extern.slf4j.Slf4j;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Slf4j
public class WebfluxGameTasksScheduler implements GameTasksScheduler {

    private final Scheduler mainGameScheduler;

    public WebfluxGameTasksScheduler(Scheduler mainGameScheduler) {
        this.mainGameScheduler = mainGameScheduler;
    }

    @Override
    public void schedule(List<Task> tasks) {
        Flux.fromIterable(tasks)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(task ->
                        Mono.delay(task.delay())
                                .publishOn(mainGameScheduler)
                                .doOnNext(ignored -> task.action().run())
                )
                .onErrorContinue((throwable, o) -> log.error("Error in task execution", throwable))
                .subscribe();
    }
}
