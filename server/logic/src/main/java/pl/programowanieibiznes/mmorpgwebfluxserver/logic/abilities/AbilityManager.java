package pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.AbilityType;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;

@RequiredArgsConstructor
public class AbilityManager {

    private final GameState gameState;
    private final ClientsNotificator clientsNotificator;
    private final SpectatorsCalculator spectatorsCalculator;

    public void increase(short executorId, AbilityType abilityType) {
        gameState.getPlayerById(executorId)
                .ifPresent(currentPlayer -> {
                    if (!currentPlayer.hasAbilityPoints()) {
                        return;
                    }

                    final var upgradedPoints = currentPlayer.increaseAbility(abilityType);
                    clientsNotificator.showUpgradedAbility(executorId, abilityType, currentPlayer.getAbilityValue(abilityType), currentPlayer.toExpViewVisibleObject().abilityPoints());

                    if (abilityType == AbilityType.HEALTH) {
                        final var spectators = spectatorsCalculator.calculateForPos(currentPlayer.getPosition());
                        clientsNotificator.showNewHealth(spectators, executorId, currentPlayer.getCurrentHealth().value(), currentPlayer.getAbilities().fullHealth(), upgradedPoints);
                    }

                    if (abilityType == AbilityType.STRENGTH) {
                        clientsNotificator.showNewCapacity(executorId, currentPlayer.toPlayerStatsVisibleObject());
                    }
                });
    }
}
