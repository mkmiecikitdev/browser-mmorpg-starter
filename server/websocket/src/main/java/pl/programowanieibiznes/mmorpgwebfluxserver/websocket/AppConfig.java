package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.GameSnapshotGenerator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.MapJSON;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.SnapshotGenerator;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application.*;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.IdsSequenceRepository;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.PlayerRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Configuration
public class AppConfig {

    @Bean
    MapJSON loadMap() {
        return new MapFromJSONLoader().load();
    }

    @Bean
    public HandlerMapping createWebsocketConnection(MapJSON mapJSON, IdsSequencer idsSequencer, JwtService jwtService, PlayerRepository playerRepository, PlayerService playerService) {
        final Map<String, WebSocketHandler> websocketHandlers = new HashMap<>();
        websocketHandlers.put("/", new GameWebsocketHandler(mapJSON.map(), idsSequencer, jwtService, playerRepository, new AppGameStarePersister(playerService)));
        return new SimpleUrlHandlerMapping(websocketHandlers, -1);
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.addAllowedOrigin("http://localhost:3000");
        corsConfig.addAllowedOrigin("http://localhost:3001");
        corsConfig.addAllowedOrigin("http://localhost:3002");
        corsConfig.addAllowedOrigin("http://localhost:3003");
        corsConfig.addAllowedOrigin("https://mmorpg-web-client.vercel.app");
        corsConfig.addAllowedMethod("*");
        corsConfig.addAllowedHeader("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }

    @Bean
    @DependsOn("transactionManager")
    public DbIdsSequencer createIdsSequencer(SequenceService sequenceService) {
        log.info("------ START INITIALIZING SEQUENCERS -------");

        final var sequences = Objects.requireNonNull(sequenceService.createIdsSequencer()
                .doOnError(e -> log.error("Error initializing sequences", e))
                .block());

        log.info("------ FINISH INITIALIZING SEQUENCERS: {} -------", sequences);

        return new DbIdsSequencer(sequences.getT1().getSequence(), sequences.getT2().getSequence());
    }

    @Bean
    public SnapshotGenerator createSnapshotGenerator(IdsSequencer idsSequencer) {
        return new GameSnapshotGenerator(idsSequencer);
    }

    @Bean
    public PlayerService createPlayerService(MapJSON mapJSON, SnapshotGenerator snapshotGenerator, PlayerRepository playerRepository, IdsSequenceRepository idsSequenceRepository, JwtService jwtService, DbIdsSequencer dbIdsSequencer) {
        final var playerSpawnPos = mapJSON.playerSpawnPos();
        return new PlayerService(
                snapshotGenerator,
                playerRepository,
                idsSequenceRepository,
                jwtService,
                dbIdsSequencer,
                new BCryptPasswordEncoder(),
                new PositionView(playerSpawnPos.x(), playerSpawnPos.y())
        );
    }
}