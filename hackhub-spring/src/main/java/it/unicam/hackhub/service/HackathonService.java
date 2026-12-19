package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.HackathonBuilder;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** UC12 Crea hackathon, UC01 Consulta hackathon, UC13 Aggiungi mentore. */
@Service
@Transactional
public class HackathonService {
    private final HackathonRepository hackathonRepository;
    private final StaffRepository staffRepository;

    public HackathonService(HackathonRepository hackathonRepository, StaffRepository staffRepository) {
        this.hackathonRepository = hackathonRepository;
        this.staffRepository = staffRepository;
    }

    /** UC12 - l'organizzatore crea un hackathon con giudice e mentori. */
    public Hackathon creaHackathon(Long idOrganizzatore, CreaHackathonRequest r) {
        if (hackathonRepository.existsByNome(r.nome()))
            throw new IllegalStateException("Esiste già un hackathon con questo nome");
        MembroStaff organizzatore = trovaStaff(idOrganizzatore);
        MembroStaff giudice = trovaStaff(r.idGiudice());
        List<Long> idMentori = r.idMentori() == null ? List.of() : r.idMentori();
        List<MembroStaff> mentori = idMentori.stream().map(this::trovaStaff).toList();
        Hackathon h = new HackathonBuilder()
                .nome(r.nome()).regolamento(r.regolamento())
                .scadenzaIscrizioni(r.scadenzaIscrizioni()).dataInizio(r.dataInizio()).dataFine(r.dataFine())
                .luogo(r.luogo()).premio(r.premio()).dimensioneMaxTeam(r.dimensioneMaxTeam())
                .organizzatore(organizzatore).giudice(giudice).mentori(mentori)
                .build();                                   // le regole di UC12 le controlla il Builder
        return hackathonRepository.save(h);
    }

    /** UC01 - chiunque, anche il Visitatore, vede gli hackathon. */
    @Transactional(readOnly = true)
    public List<Hackathon> consultaHackathon() {
        return hackathonRepository.findAll();
    }

    /** UC13 - solo l'organizzatore aggiunge un mentore. */
    public void aggiungiMentore(Long idOrganizzatore, Long idHackathon, Long idMentore) {
        Hackathon h = trovaHackathon(idHackathon);
        if (!h.getOrganizzatore().getId().equals(idOrganizzatore))
            throw new IllegalStateException("Solo l'organizzatore può aggiungere mentori");
        h.aggiungiMentore(trovaStaff(idMentore));
    }

    private Hackathon trovaHackathon(Long id) {
        return hackathonRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
    }

    private MembroStaff trovaStaff(Long id) {
        if (id == null) throw new IllegalArgumentException("Membro dello staff non indicato");
        return staffRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Membro dello staff non trovato"));
    }
}