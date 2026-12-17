package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.StatoSegnalazione;
import it.unicam.hackhub.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SegnalazioneRepository extends JpaRepository<Segnalazione, Long> {
    List<Segnalazione> findByHackathon(Hackathon h);
    boolean existsByMentoreAndTeamAndStato(MembroStaff m, Team t, StatoSegnalazione s);
}