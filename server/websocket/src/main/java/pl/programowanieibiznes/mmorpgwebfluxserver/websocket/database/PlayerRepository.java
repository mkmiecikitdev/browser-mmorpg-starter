package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerRepository extends ReactiveMongoRepository<PlayerDocument, Short> {

    Mono<PlayerDocument> findByUsername(String username);

}
