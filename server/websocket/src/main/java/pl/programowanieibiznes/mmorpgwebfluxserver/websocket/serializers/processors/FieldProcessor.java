package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.FieldView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Optional;

@RequiredArgsConstructor
public class FieldProcessor implements CommandSerializer.Processor {

    private final short currentPlayerId;
    private final FieldView field;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        dos.writeByte(field.tileId());

        Optional.ofNullable(field.obstacleId())
                .ifPresentOrElse(it -> checkedRun(() -> {
                    dos.writeByte(0x01);
                    dos.writeByte(it);
                }), () -> checkedRun(() -> dos.writeByte(0x00)));

        dos.writeByte(field.items().size());
        field.items()
                .forEach(item -> checkedRun(() -> new ItemProcessor(item).process(dos)));


        final var otherPlayers = field.players()
                .stream()
                .filter(it -> it.id() != currentPlayerId)
                .toList();

        dos.writeByte(otherPlayers.size());

        otherPlayers
                .forEach(otherPlayer -> checkedRun(() -> new CreatureProcessor(otherPlayer).process(dos)));
    }

    interface CheckedRunnable {
        void run() throws IOException;
    }

    private static void checkedRun(CheckedRunnable runnable) {
        try {
            runnable.run();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
