package org.sportsclub.dam.sports_club_manager.application;

import jakarta.validation.Valid;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/rest/data/players")
public interface PlayerRESTDataService {
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    List<Player> list();

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Player getById(@PathVariable("id") UUID id);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Player create(@Valid @RequestBody Player player);

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    Player update(@PathVariable("id") UUID id, @Valid @RequestBody Player player);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") UUID id);
}
