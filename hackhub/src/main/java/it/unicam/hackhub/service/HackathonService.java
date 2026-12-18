package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.HackathonBuilder;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;

import java.util.List;
import java.util.NoSuchElementException;

public class HackathonService {
    private final HackathonRepository hackathonRepository;
    private final StaffRepository staffRepository;

    public HackathonService(HackathonRepository hackathonRepository, StaffRepository staffRepository) {
        this.hackathonRepository = hackathonRepository;
        this.staffRepository = staffRepository;
    }

    /** UC12 - Crea hackathon */
    public Hackathon creaHackathon(Long idOrganizzatore, CreaHackathonRequest r) {
        MembroStaff organizzatore = trovaStaff(idOrganizzatore);
        MembroStaff giudice = trovaStaff(r.idGiudice());
        List<MembroStaff> mentori = r.idMentori().stream().map(this::trovaStaff).toList();

        if (hackathonRepository.existsByNome(r.nome()))
            throw new IllegalArgumentException("Esiste già un hackathon chiamato " + r.nome());

        Hackathon hackathon = new HackathonBuilder()
                .nome(r.nome())
                .regolamento(r.regolamento())
                .scadenzaIscrizioni(r.scadenzaIscrizioni())
                .dataInizio(r.dataInizio())
                .dataFine(r.dataFine())
                .luogo(r.luogo())
                .premio(r.premio())
                .dimensioneMaxTeam(r.dimensioneMaxTeam())
                .organizzatore(organizzatore)
                .giudice(giudice)
                .mentori(mentori)
                .build();

        return hackathonRepository.save(hackathon);
    }

    /** UC01 - Consulta hackathon */
    public List<Hackathon> consultaHackathon() {
        return hackathonRepository.findAll();
    }

    /** UC13 - Aggiungi mentore */
    public void aggiungiMentore(Long idOrganizzatore, Long idHackathon, Long idMentore) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        if (!hackathon.getOrganizzatore().getId().equals(idOrganizzatore))
            throw new IllegalStateException("Solo l'organizzatore può aggiungere mentori");
        hackathon.aggiungiMentore(trovaStaff(idMentore));
        hackathonRepository.save(hackathon);
    }

    private Hackathon trovaHackathon(Long id) {
        return hackathonRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Hackathon " + id + " non trovato"));
    }

    private MembroStaff trovaStaff(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Membro dello staff " + id + " non trovato"));
    }
}
