package pl.programowanieibiznes.mmorpgwebfluxserver.logic.moveitem;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;

@RequiredArgsConstructor
public class MoveItemManager {

    private final GameState gameState;
    private final ClientsNotificator clientsNotificator;
    private final SpectatorsCalculator spectatorsCalculator;

    public void moveItem(short executorId, Position startPos, Position endPos) {
        gameState.getPlayerById(executorId)
                .ifPresent(currentPlayer -> {
                    if (currentPlayer.getPosition().isNextTo(startPos)) {
                        final var startField = gameState.getFieldByPosition(startPos);
                        if (startField.hasNoItems()) {
                            System.out.println("MOVE - NO ACTION");
                            return;
                        }

                        final var endField = gameState.getFieldByPosition(endPos);

                        if (endField.hasObstacle()) {
                            return;
                        }

                        final var itemToMove = startField.popFirstItem();
                        clientsNotificator.removeItem(spectatorsCalculator.calculateForPos(startPos), itemToMove.getId());

                        if (endField.calculatePushItemEffect() == PushItemEffect.PLACE) {
                            itemToMove.updatePosition(endPos);
                            endField.pushItem(itemToMove);
                            clientsNotificator.addItem(spectatorsCalculator.calculateForPos(endPos), itemToMove.toVisibleObject());
                        }

                        return;
                    }

                    System.out.println("MOVE - FIELD IS TOO FAR");
                    // todo walk
                });
    }
}
