package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.StatoInvito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvitoRepository extends JpaRepository<Invito, Long> {
    List<Invito> findByInvitato(Utente invitato);
    // al posto di existsInAttesa: nel service si chiama con StatoInvito.IN_ATTESA
    boolean existsByTeamAndInvitatoAndStato(Team team, Utente invitato, StatoInvito stato);
}
