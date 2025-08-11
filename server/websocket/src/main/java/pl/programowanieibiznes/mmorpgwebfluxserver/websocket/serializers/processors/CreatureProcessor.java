package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.CreatureView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@RequiredArgsConstructor
public class CreatureProcessor implements CommandSerializer.Processor {

    private final CreatureView creatureView;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        dos.writeShort(creatureView.id());
        dos.writeByte(creatureView.typeId());
        new DirectionProcessor(Optional
                .ofNullable(creatureView.standDirection())
                .orElse(creatureView.walkDirection())).process(dos);

        final var nameBytes = creatureView.name().getBytes(StandardCharsets.UTF_8);
        dos.writeByte(nameBytes.length);
        dos.write(nameBytes);

        dos.writeShort(creatureView.allHp());
        dos.writeShort(creatureView.currentHp());
    }
}
