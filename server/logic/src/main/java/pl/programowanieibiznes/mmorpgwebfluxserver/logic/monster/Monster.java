package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.Getter;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities.Abilities;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.CurrentHealth;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.Fight;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;

public class Monster extends Creature {

    private final MonsterSpawn monsterSpawn;

    @Getter
    private final MonsterBehaviorType behaviorType;

    public Monster(short id, byte typeId, String name, Position position, Abilities abilities, MonsterSpawn monsterSpawn, MonsterBehaviorType behaviorType) {
        super(id, typeId, name, Direction.DOWN, null, position, abilities, new Fight(), new CurrentHealth(abilities.fullHealth()), behaviorType != MonsterBehaviorType.FRIENDLY);
        this.monsterSpawn = monsterSpawn;
        this.behaviorType = behaviorType;
    }

    @Override
    public long getExpForKill() {
        return 10;
    }

    @Override
    public void executeAfterDeadActions() {
        monsterSpawn.scheduleSpawn();
    }

    @Override
    protected double slowDownFactor() {
        return 1;
    }

    @Override
    protected double lightness() {
        return 1;
    }

}
