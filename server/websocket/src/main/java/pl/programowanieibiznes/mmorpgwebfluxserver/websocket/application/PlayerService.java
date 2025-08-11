package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.SnapshotGenerator;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.controller.JwtDto;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.controller.RegisterSuccessfulDto;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.IdsSequenceRepository;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.PlayerDocument;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.PlayerRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class PlayerService {

    private final SnapshotGenerator gameSnapshotGenerator;
    private final PlayerRepository playerRepository;
    private final IdsSequenceRepository idsSequenceRepository;
    private final JwtService jwtService;
    private final DbIdsSequencer idsSequencer;
    private final PasswordEncoder passwordEncoder;
    private final PositionView startingPlayerPosition;

    @Transactional
    public Mono<RegisterSuccessfulDto> registerPlayer(String username, String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            return Mono.error(GameError.PASSWORD_NO_MATCH.toException());
        }

        return playerRepository.findByUsername(username)
                .flatMap(existingPlayerDocument -> Mono.<PlayerDocument>error(GameError.USERNAME_EXISTS.toException()))
                .switchIfEmpty(Mono.defer(() -> {
                    final var encodedPassword = passwordEncoder.encode(password);

                    return playerRepository.save(createPlayerDocument(username, encodedPassword, startingPlayerPosition))
                            .flatMap(savedPlayer -> idsSequenceRepository.findPlayerSequence()
                                    .flatMap(sequenceDoc -> idsSequenceRepository.save(sequenceDoc.updateSequence(idsSequencer.getPlayerIdSequence())))
                                    .thenReturn(savedPlayer));
                }))
                .map(it -> new RegisterSuccessfulDto(it.getId()));
    }

    public Mono<JwtDto> loginPlayer(String username, String password) {
        return playerRepository.findByUsername(username)
                .flatMap(playerDocument -> {
                    if (checkPassword(playerDocument, password)) {
                        String token = jwtService.generateToken(String.valueOf(playerDocument.getId()));
                        return Mono.just(new JwtDto(token));
                    } else {
                        return Mono.error(GameError.INVALID_CREDENTIALS.toException());
                    }
                })
                .switchIfEmpty(Mono.error(GameError.PLAYER_NOT_FOUND.toException()));
    }

    public Mono<PlayerDocument> persistPlayer(PlayerSnapshot playerSnapshot) {
        return playerRepository.findById(playerSnapshot.id())
                .flatMap(doc -> playerRepository.save(doc.update(playerSnapshot)))
                .doOnError(error -> log.error("Error persisting player", error));
    }

    @Transactional
    public Flux<PlayerDocument> persistPlayers(List<PlayerSnapshot> playerSnapshots) {
        return Mono.fromCallable(() ->
                        playerSnapshots.stream()
                                .collect(Collectors.toMap(PlayerSnapshot::id, snapshot -> snapshot))
                )
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(snapshotMap ->
                        playerRepository.findAllById(snapshotMap.keySet())
                                .collectList()
                                .flatMapMany(docs -> playerRepository.saveAll(
                                        docs.stream()
                                                .map(it -> it.update(snapshotMap.get(it.getId())))
                                                .collect(Collectors.toList())
                                ))
                )
                .doOnError(error -> log.error("Error persisting players", error));
    }

    private boolean checkPassword(PlayerDocument playerDocument, String rawPassword) {
        return passwordEncoder.matches(rawPassword, playerDocument.getPassword());
    }

    private PlayerDocument createPlayerDocument(String username, String encodedPassword, PositionView position) {
        final var playerSnapshot = gameSnapshotGenerator.createPlayer(username, position);
        return new PlayerDocument(playerSnapshot.id(), username, encodedPassword, playerSnapshot);
    }
}
