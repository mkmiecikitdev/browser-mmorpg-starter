package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ChunkView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.FieldView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Objects;

@RequiredArgsConstructor
public class LoadNewChunksProcessor implements CommandSerializer.Processor {

    private final short currentPlayerId;
    private final ChunkView chunkView;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        dos.writeByte((byte) (chunkView.offsetX()));
        dos.writeByte((byte) (chunkView.offsetY()));
        final var map = chunkView.map();

        byte currentRowIdx = 0;
        for (FieldView[] row : map) {
            byte start = (byte) (row.length);
            byte finish = (byte) (row.length - 1);
            boolean setFinish = false;

            for (byte i = 0; i < row.length; ++i) {
                if (start == row.length) {
                    if (Objects.nonNull(row[i])) {
                        start = i;
                    }
                } else if (Objects.isNull(row[i]) && !setFinish) {
                    finish = (byte) (i - 1);
                    setFinish = true;
                }
            }

            dos.writeByte(currentRowIdx++);
            dos.writeByte(start);
            dos.writeByte(finish);

            for (FieldView field : row) {
                if (Objects.nonNull(field)) {
                    new FieldProcessor(currentPlayerId, field).process(dos);
                }
            }
        }
    }
}
