package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.IdsSequenceDocument;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database.IdsSequenceRepository;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

@Slf4j
@Service
@RequiredArgsConstructor
public class SequenceService {

    private final IdsSequenceRepository idsSequenceRepository;

    @Transactional
    public Mono<Tuple2<IdsSequenceDocument, IdsSequenceDocument>> createIdsSequencer() {
        return initializeSequence(idsSequenceRepository, IdsSequenceDocument.PLAYER_SEQUENCE_ID)
                .flatMap(playerSequence ->
                        initializeSequence(idsSequenceRepository, IdsSequenceDocument.ITEM_SEQUENCE_ID)
                                .map(itemSequence -> Tuples.of(playerSequence, itemSequence))
                );
    }

    private Mono<IdsSequenceDocument> initializeSequence(IdsSequenceRepository repository, String type) {
        return repository.findById(type)
                .doOnNext(it -> log.info("IDS SEQUENCE DOCUMENT FOUND FOR TYPE: {}, THREAD: {}", type, Thread.currentThread().getName()))
                .switchIfEmpty(Mono.defer(() -> {
                    log.info("CREATING NEW IDS SEQUENCE DOCUMENT FOR TYPE: {}, THREAD: {}", type, Thread.currentThread().getName());
                    final var newDoc = IdsSequenceDocument.init(type);
                    return repository.save(newDoc);
                }));
    }
}
