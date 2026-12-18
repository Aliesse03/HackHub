package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;

import java.util.List;
import java.util.Optional;

public interface HackathonRepository {
    Hackathon save(Hackathon hackathon);
    Optional<Hackathon> findById(Long id);
    List<Hackathon> findAll();
    boolean existsByNome(String nome);
}
