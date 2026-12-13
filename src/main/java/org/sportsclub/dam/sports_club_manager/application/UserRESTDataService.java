package org.sportsclub.dam.sports_club_manager.application;

import jakarta.validation.Valid;
import org.sportsclub.dam.sports_club_manager.application.dtos.UserRequest;
import org.sportsclub.dam.sports_club_manager.application.dtos.UserView;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/rest/data/users")
public interface UserRESTDataService {
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    List<UserView> list();

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    UserView getById(@PathVariable("id") UUID id);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    UserView create(@Valid @RequestBody UserRequest request);

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    UserView update(@PathVariable("id") UUID id, @Valid @RequestBody UserRequest request);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") UUID id);
}
