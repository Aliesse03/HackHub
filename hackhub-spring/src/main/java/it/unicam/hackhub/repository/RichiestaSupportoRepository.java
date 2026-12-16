package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.StatoRichiesta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RichiestaSupportoRepository extends JpaRepository<RichiestaSupporto, Long> {
    List<RichiestaSupporto> findByHackathonAndStato(Hackathon hackathon, StatoRichiesta stato);
}
