package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.GameEntry;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.*;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application.JwtService;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.PlayerRepository;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.HashMap;

@Slf4j
public class GameWebsocketHandler implements WebSocketHandler {
    private final Scheduler GAME_SCHEDULER = Schedulers.newSingle("game-logic-single-scheduler");
    private final SessionManager sessionManager;
    private final Game game;
    private final GameRouter gameRouter;
    private final JwtService jwtService;
    private final PlayerRepository playerRepository;

    public GameWebsocketHandler(MapJSONField[] rawJSONMap, IdsSequencer idsSequencer, JwtService jwtService, PlayerRepository playerRepository, GameStatePersister gameStatePersister) {
        this.jwtService = jwtService;
        this.playerRepository = playerRepository;
        this.sessionManager = new SessionManager(new HashMap<>());
        this.game = GameEntry.init(
                rawJSONMap,
                new WebfluxClientsNotificator(sessionManager),
                new WebfluxGameTasksScheduler(GAME_SCHEDULER),
                idsSequencer,
                gameStatePersister
        );
        this.gameRouter = new GameRouter(
                new TextDeserializer(),
                new VectorDeserializer(),
                new PlayerIdDeserializer(),
                new DoActionDeserializer(),
                new MoveItemDeserializer(),
                game
        );
    }

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        final var token = session.getHandshakeInfo().getUri().getQuery().split("token=")[1];
        final var playerId = jwtService.validateTokenAndExtractUserId(token);

        return playerRepository.findById(playerId)
                .doOnNext(it -> log.info("Loading player: {}", Thread.currentThread().getName()))
                .map(it -> new PlayerData(it.getSnapshot(), it.getUsername()))
                .publishOn(GAME_SCHEDULER)
                .flatMap(it -> {
                    log.info("New client connected. Id: {}. Thread: {}", playerId, Thread.currentThread().getName());

                    if (sessionManager.containsSession(it.playerSnapshot.id())) {
                        log.info("Player already in game.");
                        return Mono.just(true);
                    } else {
                        sessionManager.addSession(it.playerSnapshot.id(), session);
                        game.connectPlayer(it.playerSnapshot, it.username);
                        return Mono.just(false);
                    }
                })
                .flatMap(closeSession -> {
                    if (closeSession) {
                        return session.close();
                    }

                    return session.receive()
                            .map(WebSocketMessage::getPayload)
                            .map(payload -> gameRouter.route(payload, playerId))
                            .publishOn(GAME_SCHEDULER)
                            .doOnNext(Runnable::run)
                            .doOnError(e -> log.error("Handler doOnError", e))
                            .doFinally(signalType -> {
                                game.disconnectPlayer(playerId);
                                sessionManager.removeSession(playerId);
                                log.info("Client disconnected. Id: {}", playerId);
                            })
                            .then();
                });
    }


    record PlayerData(PlayerSnapshot playerSnapshot, String username) {

    }
}