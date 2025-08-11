package pl.programowanieibiznes.mmorpgwebfluxserver.logic.items;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.common.IdentifiableObject;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ItemView;


public abstract class Item extends IdentifiableObject {

    public Item(short id, byte typeId, Position position) {
        super(id, typeId, position);
    }

    public ItemView toVisibleObject() {
        return new ItemView(getId(), getTypeId(), getPosition().toVisibleObject());
    }
}
