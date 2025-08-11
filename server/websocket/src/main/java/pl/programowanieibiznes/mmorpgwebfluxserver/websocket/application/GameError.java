package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

public enum GameError {

    PASSWORD_NO_MATCH,
    USERNAME_EXISTS,
    INVALID_CREDENTIALS,
    PLAYER_NOT_FOUND,
    ;

    public GameException toException() {
        return new GameException(this);
    }
}
