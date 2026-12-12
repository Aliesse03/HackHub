package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.pagamento.ServizioPagamento;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.TeamRepository;

import java.util.NoSuchElementException;

public class VincitoreService {
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final ServizioPagamento servizioPagamento; // dipende dall'interfaccia, non dall'adapter

    public VincitoreService(HackathonRepository h, TeamRepository t, ServizioPagamento p) {
        this.hackathonRepository = h;
        this.teamRepository = t;
        this.servizioPagamento = p;
    }

    /** UC14 - Proclama vincitore */
    public void proclamaVincitore(Long idOrganizzatore, Long idHackathon, Long idTeam) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
        if (!hackathon.getOrganizzatore().getId().equals(idOrganizzatore))
            throw new IllegalStateException("Solo l'organizzatore può proclamare il vincitore");
        Team team = teamRepository.findById(idTeam)
                .orElseThrow(() -> new NoSuchElementException("Team non trovato"));

        hackathon.proclamaVincitore(team);                         // lo stato controlla e passa a "concluso"
        servizioPagamento.erogaPremio(team, hackathon.getPremio()); // passo 6 di UC14
        hackathonRepository.save(hackathon);
    }
}