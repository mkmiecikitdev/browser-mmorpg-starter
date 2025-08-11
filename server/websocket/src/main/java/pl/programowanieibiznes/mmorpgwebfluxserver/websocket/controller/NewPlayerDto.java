package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.controller;

public record NewPlayerDto(String username, String password, String confirmedPassword) {
}
