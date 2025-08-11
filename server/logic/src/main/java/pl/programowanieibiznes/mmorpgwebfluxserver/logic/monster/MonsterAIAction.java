package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import java.util.function.BiConsumer;

@FunctionalInterface
public interface MonsterAIAction extends BiConsumer<Monster, Runnable> {

}
