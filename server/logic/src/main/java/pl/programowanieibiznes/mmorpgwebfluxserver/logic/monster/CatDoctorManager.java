package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;

import java.util.Random;

@RequiredArgsConstructor
public class CatDoctorManager {

    private final ClientsNotificator clientsNotificator;
    private final SpectatorsCalculator spectatorsCalculator;

    public void heal(Player player, Creature cat) {
        final var addingHp = player.addCurrentHealth((short) 1);

        if (addingHp > 0) {
            final var spectators = spectatorsCalculator.calculateForPos(player.getPosition());
            clientsNotificator.showNewHealth(spectators, player.getId(), player.getCurrentHealth().value(), player.getAbilities().fullHealth(), (short) 1);
        }

        final var spectatorsForCat = spectatorsCalculator.calculateForPos(cat.getPosition());
        clientsNotificator.showSound(spectatorsForCat, cat.getId(), randomSound());
    }

    private String randomSound() {
        return new Random().nextInt() % 2 == 0 ? "Purrr..." : "Meow...";
    }
}
