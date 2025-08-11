package pl.programowanieibiznes.mmorpgwebfluxserver.logic.actions;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.FightManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.log.LogHelper;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster.CatDoctorManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster.MonsterPrefabricate;

@RequiredArgsConstructor
public class DoUseActionManager {

    private final GameState gameState;
    private final FightManager fightManager;
    private final CatDoctorManager catDoctorManager;

    public void doAction(short executorId, Position posToUse) {
        final var fieldToUse = gameState.getFieldByPosition(posToUse);

        gameState.getPlayerById(executorId)
                .ifPresent(currentPlayer -> {
                    if (fieldToUse.hasOtherCreature(executorId)) {
                        final var creatureToDoAction = fieldToUse.getFirstCreature(executorId);

                        if (creatureToDoAction.canBeAttacked()) {
                            if (fightManager.hasAlreadyThisTarget(currentPlayer, fieldToUse.getAllCreaturesIds())) {
                                fightManager.clearTarget(currentPlayer);
                            } else {
                                fightManager.setNewTarget(currentPlayer, creatureToDoAction);
                                if (currentPlayer.getPosition().isNextTo(posToUse)) {
                                    fightManager.startAttack(currentPlayer, creatureToDoAction);
                                }
                            }

                            return;
                        } else if (creatureToDoAction.getTypeId() == MonsterPrefabricate.BROWN_CAT.getTypeId() && currentPlayer.getPosition().isNextTo(posToUse)) {
                            catDoctorManager.heal(currentPlayer, creatureToDoAction);
                        }

                        fightManager.clearTarget(currentPlayer);
                        return;
                    }

                    fightManager.clearTarget(currentPlayer);

                    if (currentPlayer.getPosition().isNextTo(posToUse)) {
                        if (false) {
                            // other actions like eat, open box etc.
                        } else {
                            LogHelper.log("NO ACTION");
                        }

                        return;
                    }

                    LogHelper.log("FIELD IS TOO FAR");
                    // todo walk
                });
    }
}
