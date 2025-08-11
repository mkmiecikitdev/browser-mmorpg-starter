package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerStatsView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;


@RequiredArgsConstructor
public class PlayerStatsProcessor implements CommandSerializer.Processor {

    private final PlayerStatsView playerStatsView;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        new ExpProcessor(playerStatsView.expView()).process(dos);
        dos.writeShort(playerStatsView.strength());
        dos.writeShort(playerStatsView.meleeWeaponUseTechnique());
        dos.writeShort(playerStatsView.shieldUsageTechnique());
        dos.writeShort(playerStatsView.reflex());
        dos.writeShort(playerStatsView.precision());
        dos.writeShort(playerStatsView.meleeAttackSpeed());
        dos.writeShort(playerStatsView.walkSpeed());
        dos.writeShort(playerStatsView.capacity());
        dos.writeByte(playerStatsView.loadPercent());
    }
}
