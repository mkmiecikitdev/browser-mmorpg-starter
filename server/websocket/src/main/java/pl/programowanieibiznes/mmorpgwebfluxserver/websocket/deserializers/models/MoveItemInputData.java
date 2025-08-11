package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers.models;

import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;

public record MoveItemInputData(PositionView startPos, PositionView endPos) {
}
