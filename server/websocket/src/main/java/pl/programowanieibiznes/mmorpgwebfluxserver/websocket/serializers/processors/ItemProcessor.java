package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ItemView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;

@RequiredArgsConstructor
public class ItemProcessor implements CommandSerializer.Processor {

    private final ItemView itemView;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        dos.writeShort(itemView.id());
        dos.writeByte(itemView.typeId());
    }
}