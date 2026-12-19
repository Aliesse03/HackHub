package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.pagamento.ServizioPagamento;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

/** UC14 Proclama vincitore. */
@Service
@Transactional
public class VincitoreService {
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final ServizioPagamento servizioPagamento; // Spring passa il PagamentoAdapter

    public VincitoreService(HackathonRepository h, TeamRepository t, ServizioPagamento p) {
        this.hackathonRepository = h;
        this.teamRepository = t;
        this.servizioPagamento = p;
    }

    public void proclamaVincitore(Long idOrganizzatore, Long idHackathon, Long idTeam) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
        if (!hackathon.getOrganizzatore().getId().equals(idOrganizzatore))
            throw new IllegalStateException("Solo l'organizzatore può proclamare il vincitore");
        Team team = teamRepository.findById(idTeam)
                .orElseThrow(() -> new NoSuchElementException("Team non trovato"));

        hackathon.proclamaVincitore(team);                          // lo stato controlla e passa a "concluso"
        servizioPagamento.erogaPremio(team, hackathon.getPremio());  // passo 6 di UC14
    }
}