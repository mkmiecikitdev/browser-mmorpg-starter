package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;


public interface IdsSequenceRepository extends ReactiveMongoRepository<IdsSequenceDocument, String> {

    default Mono<IdsSequenceDocument> findPlayerSequence() {
        return findById(IdsSequenceDocument.PLAYER_SEQUENCE_ID);
    }

    default Mono<IdsSequenceDocument> findItemSequence() {
        return findById(IdsSequenceDocument.ITEM_SEQUENCE_ID);
    }

}