package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ExpView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;


@RequiredArgsConstructor
public class ExpProcessor implements CommandSerializer.Processor {

    private final ExpView expView;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        dos.writeShort(expView.level());
        dos.writeLong(expView.currentExp());
        dos.writeLong(expView.currentExpToNextLvl());
        dos.writeLong(expView.allExpToNextLvl());
        dos.writeShort(expView.abilityPoints());
    }
}
