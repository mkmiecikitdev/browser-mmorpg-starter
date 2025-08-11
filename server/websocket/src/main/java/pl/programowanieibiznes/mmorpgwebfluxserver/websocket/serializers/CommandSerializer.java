package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers;

import lombok.extern.slf4j.Slf4j;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.*;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors.CreatureProcessor;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors.DirectionProcessor;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors.ExpProcessor;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors.ItemProcessor;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CommandSerializer {

    private final List<Processor> processors;

    public CommandSerializer(byte commandCode) {
        this.processors = new ArrayList<>();
        this.processors.add(dos -> dos.writeByte(commandCode));
    }

    public CommandSerializer writeLongText(String text) {
        processors.add(dos -> {
            final var bytes = text.getBytes(StandardCharsets.UTF_8);
            dos.writeShort(bytes.length);
            dos.write(bytes);
        });
        return this;
    }

    public CommandSerializer writeShortText(String text) {
        processors.add(dos -> {
            final var bytes = text.getBytes(StandardCharsets.UTF_8);
            dos.writeByte(bytes.length);
            dos.write(bytes);
        });
        return this;
    }

    public CommandSerializer writeBoolean(boolean b) {
        processors.add(dos -> dos.writeBoolean(b));
        return this;
    }

    public CommandSerializer writeByte(byte value) {
        processors.add(dos -> dos.writeByte(value));
        return this;
    }

    public CommandSerializer writeShort(short value) {
        processors.add(dos -> dos.writeShort(value));
        return this;
    }

    public CommandSerializer writeLong(long value) {
        processors.add(dos -> dos.writeLong(value));
        return this;
    }

    public CommandSerializer writeStandDirection(Direction direction) {
        processors.add(new DirectionProcessor(direction));
        return this;
    }

    public CommandSerializer writeCharacter(CreatureView creatureView) {
        processors.add(new CreatureProcessor(creatureView));
        return this;
    }

    public CommandSerializer writePosition(PositionView positionView) {
        processors.add(dos -> {
            dos.writeShort(positionView.x());
            dos.writeShort(positionView.y());
        });
        return this;
    }

    public CommandSerializer writeItem(ItemView itemView) {
        processors.add(new ItemProcessor(itemView));
        return this;
    }

    public CommandSerializer writeExp(ExpView expView) {
        processors.add(new ExpProcessor(expView));
        return this;
    }

    public CommandSerializer writeCustom(Processor processor) {
        processors.add(processor);
        return this;
    }

    public ByteBuffer serialize() {
        final var baos = new ByteArrayOutputStream();
        final var dos = new DataOutputStream(baos);

        processors.forEach(it -> {
            try {
                it.process(dos);
            } catch (IOException e) {
                log.error("Cannot serialize", e);
                throw new RuntimeException("Cannot continue the game", e);
            }
        });

        try {
            dos.flush();
        } catch (IOException e) {
            log.error("Cannot serialize", e);
            throw new RuntimeException("Cannot continue the game", e);
        }

        return ByteBuffer.wrap(baos.toByteArray());
    }

    @FunctionalInterface
    public interface Processor {

        void process(DataOutputStream dataOutputStream) throws IOException;

    }
}
