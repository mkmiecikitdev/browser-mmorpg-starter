package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application.PlayerService;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @PostMapping("/players")
    public Mono<RegisterSuccessfulDto> registerPlayer(@RequestBody NewPlayerDto newPlayer) {
        return playerService.registerPlayer(newPlayer.username(), newPlayer.password(), newPlayer.confirmedPassword());
    }

    @PostMapping("/players/login")
    public Mono<JwtDto> loginPlayer(@RequestBody LoginPlayerDto loginPlayer) {
        return playerService.loginPlayer(loginPlayer.username(), loginPlayer.password());
    }
}
