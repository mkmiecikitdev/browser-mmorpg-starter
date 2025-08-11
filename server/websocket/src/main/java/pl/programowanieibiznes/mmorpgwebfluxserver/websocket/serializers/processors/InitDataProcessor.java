package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.FieldView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.InitData;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;

@RequiredArgsConstructor
public class InitDataProcessor implements CommandSerializer.Processor {

    private final InitData initData;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        new CreatureProcessor(initData.creatureView()).process(dos);
        new PlayerStatsProcessor(initData.playerStatsView()).process(dos);
        dos.writeShort(initData.startGlobalX());
        dos.writeShort(initData.startGlobalY());
        dos.writeByte(initData.visibleRows());
        dos.writeByte(initData.visibleCols());
        dos.writeByte(initData.xOffsetToRefreshMap());
        dos.writeByte(initData.yOffsetToRefreshMap());
        final var map = initData.map();
        dos.writeByte(map.length);
        dos.writeByte(map[0].length);

        for (FieldView[] row : map) {
            for (FieldView field : row) {
                new FieldProcessor(initData.creatureView().id(), field).process(dos);
            }
        }
    }
}
