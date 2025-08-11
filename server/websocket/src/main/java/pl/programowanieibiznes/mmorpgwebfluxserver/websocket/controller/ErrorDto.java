package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.controller;

import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application.GameError;

public record ErrorDto(GameError error) {
}
