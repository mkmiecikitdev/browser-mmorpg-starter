package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;

@RequiredArgsConstructor
public class MonsterAI {

    private final GameState gameState;
    private final MonsterAIActionProvider monsterAIActionProvider;
    private final short monsterId;

    public void run() {
        gameState.getMonsterById(monsterId)
                .ifPresent(it -> monsterAIActionProvider.provide(it.getBehaviorType()).accept(it, this::run));
    }
}
