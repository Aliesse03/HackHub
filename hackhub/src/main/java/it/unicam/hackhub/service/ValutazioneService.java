package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;

import java.util.List;
import java.util.NoSuchElementException;

public class ValutazioneService {
    private final HackathonRepository hackathonRepository;
    private final StaffRepository staffRepository;

    public ValutazioneService(HackathonRepository h, StaffRepository s) {
        this.hackathonRepository = h;
        this.staffRepository = s;
    }

    /** UC11 - Visualizza sottomissioni: solo lo staff di QUELL'hackathon */
    public List<Sottomissione> visualizzaSottomissioni(Long idStaff, Long idHackathon) {
        Hackathon h = trovaHackathon(idHackathon);
        if (!h.isStaff(trovaStaff(idStaff)))
            throw new IllegalStateException("Non sei nello staff di questo hackathon");
        return h.getSottomissioni();
    }

    /** UC19 - Valuta sottomissione */
    public void valuta(Long idGiudice, Long idHackathon, Long idSottomissione, String giudizio, int punteggio) {
        Hackathon h = trovaHackathon(idHackathon);
        Sottomissione s = h.getSottomissioni().stream()
                .filter(x -> x.getId() != null && x.getId().equals(idSottomissione))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Sottomissione non trovata"));
        h.valuta(s, trovaStaff(idGiudice), giudizio, punteggio);
        hackathonRepository.save(h);
    }

    private Hackathon trovaHackathon(Long id) {
        return hackathonRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
    }

    private MembroStaff trovaStaff(Long id) {
        return staffRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Staff non trovato"));
    }
}
