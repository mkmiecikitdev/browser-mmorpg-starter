package pl.programowanieibiznes.mmorpgwebfluxserver.logic.chat;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;

@RequiredArgsConstructor
public class Chat {

    private final ClientsNotificator clientsNotificator;
    private final GameState gameState;

    public void send(short executorId, String message) {
        gameState.getPlayerById(executorId)
                .ifPresent(player -> {
                    final var username = player.getName();
                    final var finalMsg = username + ": " + message;
                    clientsNotificator.showMessageToAll(executorId, finalMsg);
                });
    }
}