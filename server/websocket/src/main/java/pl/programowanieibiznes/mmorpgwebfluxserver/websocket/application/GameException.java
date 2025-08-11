package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class GameException extends Throwable {

    private final GameError error;

}
