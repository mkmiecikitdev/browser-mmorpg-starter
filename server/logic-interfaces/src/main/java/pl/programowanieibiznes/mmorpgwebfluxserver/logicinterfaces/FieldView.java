package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

import java.util.List;

public record FieldView(byte tileId, Byte obstacleId, List<ItemView> items, List<CreatureView> players) {

}
