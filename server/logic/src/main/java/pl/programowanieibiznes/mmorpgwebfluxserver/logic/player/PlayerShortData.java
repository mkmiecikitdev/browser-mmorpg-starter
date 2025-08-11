package pl.programowanieibiznes.mmorpgwebfluxserver.logic.player;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;

public record PlayerShortData(String username, Position position) {
}
