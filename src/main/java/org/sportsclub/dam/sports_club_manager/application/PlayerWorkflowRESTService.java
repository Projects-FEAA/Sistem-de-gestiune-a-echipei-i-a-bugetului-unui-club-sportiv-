package org.sportsclub.dam.sports_club_manager.application;

import jakarta.validation.Valid;
import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.PlayerView;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RequestMapping("/rest/appservice/players")
public interface PlayerWorkflowRESTService {
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    PlayerView register(@Valid @RequestBody PlayerRequest request, Principal principal);

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    PlayerView update(@PathVariable("id") UUID id, @Valid @RequestBody PlayerRequest request, Principal principal);

    @PostMapping(value = "/{id}/deactivate", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    PlayerView deactivate(@PathVariable("id") UUID id, Principal principal);

    @PostMapping(value = "/{id}/activate", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    PlayerView activate(@PathVariable("id") UUID id, Principal principal);

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    PlayerView get(@PathVariable("id") UUID id, Principal principal);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    List<PlayerView> list(Principal principal);
}
