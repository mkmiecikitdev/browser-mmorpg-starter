package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.concurrent.atomic.AtomicInteger;

@ToString
@Document(collection = "ids_sequences")
@AllArgsConstructor
@Getter
public class IdsSequenceDocument {

    public static final String PLAYER_SEQUENCE_ID = "PLAYER";
    public static final String ITEM_SEQUENCE_ID = "ITEM";

    @Id
    private final String id;

    private short sequence;

    public static IdsSequenceDocument init(String sequenceId) {
        return new IdsSequenceDocument(sequenceId, (short) 0);
    }

    public IdsSequenceDocument updateSequence(AtomicInteger sequence) {
        this.sequence = sequence.shortValue();
        return this;
    }
}
