package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

import lombok.Getter;
import lombok.ToString;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;

import java.util.concurrent.atomic.AtomicInteger;

@Getter
@ToString
public class DbIdsSequencer implements IdsSequencer {

    private final AtomicInteger playerIdSequence;
    private final AtomicInteger monsterIdSequence;
    private final AtomicInteger itemIdSequence;

    public DbIdsSequencer(short initialPlayerId, short initialItemId) {
        this.playerIdSequence = new AtomicInteger(initialPlayerId);
        this.monsterIdSequence = new AtomicInteger(IdsSequencer.MAX_PLAYER_ID);
        this.itemIdSequence = new AtomicInteger(initialItemId);
    }

    public void init(short initialPlayerId, short initialItemId) {
        this.playerIdSequence.set(initialPlayerId);
        this.itemIdSequence.set(initialItemId);
    }

    @Override
    public short nextPlayerId() {
        return (short) playerIdSequence.incrementAndGet();
    }

    @Override
    public short nextMonsterId() {
        return (short) monsterIdSequence.incrementAndGet();
    }

    @Override
    public short nextItemId() {
        return (short) itemIdSequence.incrementAndGet();
    }

    @Override
    public synchronized Snapshot getSnapshot() {
        return new Snapshot(playerIdSequence.shortValue(), itemIdSequence.shortValue());
    }
}
