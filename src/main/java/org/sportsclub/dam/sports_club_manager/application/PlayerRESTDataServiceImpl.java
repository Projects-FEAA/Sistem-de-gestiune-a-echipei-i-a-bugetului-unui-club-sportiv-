package org.sportsclub.dam.sports_club_manager.application;

import org.sportsclub.dam.sports_club_manager.domain.exception.DuplicateEntityException;
import org.sportsclub.dam.sports_club_manager.domain.exception.EntityNotFoundException;
import org.sportsclub.dam.sports_club_manager.domain.player.Player;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerEntityFactory;
import org.sportsclub.dam.sports_club_manager.infrastructure.IPlayerRepository;
import org.sportsclub.dam.sports_club_manager.services.validation.IDomainValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Transactional
public class PlayerRESTDataServiceImpl implements PlayerRESTDataService {
    @Autowired
    private IPlayerRepository playerRepository;

    @Autowired
    private IPlayerEntityFactory playerFactory;

    @Autowired
    private IDomainValidationService validation;

    @Override
    @PreAuthorize("hasAnyRole('COACH', 'MANAGER', 'FINANCIAL', 'DOCTOR')")
    @Transactional(readOnly = true)
    public List<Player> list() {
        return playerRepository.findAll();
    }

    @Override
    @PreAuthorize("hasAnyRole('COACH', 'MANAGER', 'FINANCIAL', 'DOCTOR')")
    @Transactional(readOnly = true)
    public Player getById(UUID id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Player not found: " + id));
    }

    @Override
    @PreAuthorize("hasAnyRole('COACH', 'MANAGER')")
    public Player create(Player incoming) {
        Player player = playerFactory.create(
                incoming.getName(), incoming.getBirthDate(),
                incoming.getPosition(), incoming.getJerseyNumber());
        if (incoming.isManuallyInactive()) {
            player.deactivate();
        }
        validation.validate(player);
        if (incoming.getJerseyNumber() != null
                && playerRepository.existsByJerseyNumber(incoming.getJerseyNumber())) {
            throw new DuplicateEntityException("Jersey number is already assigned.");
        }
        return playerRepository.save(player);
    }

    @Override
    @PreAuthorize("hasAnyRole('COACH', 'MANAGER')")
    public Player update(UUID id, Player incoming) {
        Player existing = getById(id);
        if (incoming.getJerseyNumber() != null
                && playerRepository.existsByJerseyNumberAndIdNot(incoming.getJerseyNumber(), id)) {
            throw new DuplicateEntityException("Jersey number is already assigned.");
        }
        existing.updateDetails(incoming.getName(), incoming.getBirthDate(),
                incoming.getPosition(), incoming.getJerseyNumber());
        if (incoming.isManuallyInactive()) {
            existing.deactivate();
        } else {
            existing.activatePlayer();
        }
        validation.validate(existing);
        return playerRepository.save(existing);
    }

    @Override
    @PreAuthorize("hasAnyRole('COACH', 'MANAGER')")
    public void delete(UUID id) {
        if (!playerRepository.existsById(id)) {
            throw new EntityNotFoundException("Player not found: " + id);
        }
        playerRepository.deleteById(id);
    }
}
