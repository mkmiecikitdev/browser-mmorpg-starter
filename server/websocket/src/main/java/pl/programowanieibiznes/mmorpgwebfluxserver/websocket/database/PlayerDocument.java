package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.database;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;

@Document(collection = "players")
@AllArgsConstructor
@Getter
public class PlayerDocument {

    @Id
    private final short id;

    private final String username;

    private final String password;

    private PlayerSnapshot snapshot;

    public PlayerDocument update(PlayerSnapshot playerSnapshot) {
        this.snapshot = playerSnapshot;
        return this;
    }
}
