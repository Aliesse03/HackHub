package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HackathonRepository extends JpaRepository<Hackathon, Long> {
    boolean existsByNome(String nome);                 // Spring scrive la query da solo
    List<Hackathon> findByTeamIscrittiContaining(Team team);
}
