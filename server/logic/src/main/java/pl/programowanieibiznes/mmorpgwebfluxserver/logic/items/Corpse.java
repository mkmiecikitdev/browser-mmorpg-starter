package pl.programowanieibiznes.mmorpgwebfluxserver.logic.items;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.typeids.ItemTypeIds;

public class Corpse extends Item {
    public Corpse(short id, Position position) {
        super(id, ItemTypeIds.PLAYER_CORPSE, position);
    }
}
