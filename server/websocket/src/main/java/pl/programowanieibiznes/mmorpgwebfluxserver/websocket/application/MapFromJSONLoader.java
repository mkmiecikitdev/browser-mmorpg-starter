package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.MapJSON;

import java.io.IOException;
import java.io.InputStream;

public class MapFromJSONLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    public MapJSON load() {
        try (InputStream in = new ClassPathResource("map.json").getInputStream()) {
            return mapper.readValue(in, MapJSON.class);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load map from classpath: map.json", e);
        }
    }
}