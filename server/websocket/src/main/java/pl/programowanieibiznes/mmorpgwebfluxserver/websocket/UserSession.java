package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.nio.ByteBuffer;
import java.util.function.Supplier;

@Slf4j
public class UserSession {
    private final Sinks.Many<Supplier<ByteBuffer>> messageSink;

    public UserSession(WebSocketSession session) {
        this.messageSink = Sinks.many().unicast().onBackpressureBuffer();
        this.messageSink.asFlux()
                .publishOn(Schedulers.boundedElastic())
                .map(Supplier::get)
                .flatMap(message -> sendIfSessionIsStillOpen(session, message))
                .subscribe();
    }

    public void send(Supplier<ByteBuffer> message) {
        messageSink.tryEmitNext(message);
    }

    public void close() {
        messageSink.tryEmitComplete();
    }

    private Mono<Void> sendIfSessionIsStillOpen(WebSocketSession session, ByteBuffer message) {
        if (!session.isOpen()) {
            log.warn("Session has already closed");
            return Mono.empty();
        }

        return session.send(Mono.just(session.binaryMessage(dataBufferFactory -> dataBufferFactory.wrap(message))))
                .doOnError(e -> log.error("Error sending message on thread: {}", Thread.currentThread().getName(), e));
    }
}