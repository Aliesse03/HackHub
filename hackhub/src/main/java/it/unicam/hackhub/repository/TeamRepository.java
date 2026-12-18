package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Team;

import java.util.List;
import java.util.Optional;

public interface TeamRepository {
    Team save(Team team);
    Optional<Team> findById(Long id);
    List<Team> findAll();
    boolean existsByNome(String nome);
}
