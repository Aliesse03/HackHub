package it.unicam.hackhub.service;

import it.unicam.hackhub.model.*;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.SegnalazioneRepository;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/** UC18 Segnala team (Mentore) e UC15 Gestisci segnalazione (Organizzatore). */
@Service
@Transactional
public class SegnalazioneService {
    private final SegnalazioneRepository segnalazioneRepository;
    private final HackathonRepository hackathonRepository;
    private final StaffRepository staffRepository;
    private final TeamRepository teamRepository;

    public SegnalazioneService(SegnalazioneRepository segnalazioneRepository, HackathonRepository hackathonRepository,
                               StaffRepository staffRepository, TeamRepository teamRepository) {
        this.segnalazioneRepository = segnalazioneRepository;
        this.hackathonRepository = hackathonRepository;
        this.staffRepository = staffRepository;
        this.teamRepository = teamRepository;
    }

    /** UC18 - il mentore segnala un team iscritto al suo hackathon. */
    public Segnalazione segnala(Long idMentore, Long idHackathon, Long idTeam, String motivazione) {
        MembroStaff mentore = trovaStaff(idMentore);
        Hackathon h = trovaHackathon(idHackathon);
        if (h.getMentori().stream().noneMatch(m -> m.getId().equals(idMentore)))
            throw new IllegalStateException("Non sei mentore di questo hackathon");
        Team team = teamRepository.findById(idTeam).orElseThrow(() -> new NoSuchElementException("Team non trovato"));
        if (h.getTeamIscritti().stream().noneMatch(t -> t.getId().equals(idTeam)))
            throw new IllegalArgumentException("Il team non è iscritto a questo hackathon");
        if (segnalazioneRepository.existsByMentoreAndTeamAndStato(mentore, team, StatoSegnalazione.APERTA))
            throw new IllegalStateException("Hai già una segnalazione aperta su questo team");   // UC18 3a
        return segnalazioneRepository.save(new Segnalazione(mentore, team, h, motivazione, LocalDateTime.now()));
    }

    /** UC15 passo 1 - l'organizzatore vede le segnalazioni del suo hackathon. */
    @Transactional(readOnly = true)
    public List<Segnalazione> segnalazioni(Long idOrganizzatore, Long idHackathon) {
        Hackathon h = trovaHackathon(idHackathon);
        controllaOrganizzatore(idOrganizzatore, h);
        return segnalazioneRepository.findByHackathon(h);
    }

    /** UC15 - l'organizzatore squalifica il team oppure archivia la segnalazione. */
    public void decidi(Long idOrganizzatore, Long idSegnalazione, boolean squalifica) {
        Segnalazione s = segnalazioneRepository.findById(idSegnalazione)
                .orElseThrow(() -> new NoSuchElementException("Segnalazione non trovata"));
        Hackathon h = s.getHackathon();
        controllaOrganizzatore(idOrganizzatore, h);
        if (squalifica) {
            s.squalifica();
            h.squalificaTeam(s.getTeam());
        } else {
            s.archivia();
        }
    }

    private void controllaOrganizzatore(Long idOrganizzatore, Hackathon h) {
        if (!h.getOrganizzatore().getId().equals(idOrganizzatore))
            throw new IllegalStateException("Solo l'organizzatore dell'hackathon gestisce le segnalazioni");
    }

    private Hackathon trovaHackathon(Long id) {
        return hackathonRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
    }

    private MembroStaff trovaStaff(Long id) {
        return staffRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Membro dello staff non trovato"));
    }
}