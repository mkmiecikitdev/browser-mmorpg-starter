package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.Builder;

import java.util.Map;

public class MonsterAIActionProvider {

    private final Map<MonsterBehaviorType, MonsterAIAction> providers;

    @Builder
    public MonsterAIActionProvider(MonsterAIAction attackingMonsterAIAction, MonsterAIAction friendlyMonsterAIAction) {
        providers = Map.of(
                MonsterBehaviorType.CLASSIC_AGGRESSIVE, attackingMonsterAIAction,
                MonsterBehaviorType.FRIENDLY, friendlyMonsterAIAction
        );
    }

    MonsterAIAction provide(MonsterBehaviorType monsterBehaviorType) {
        return providers.get(monsterBehaviorType);
    }
}
