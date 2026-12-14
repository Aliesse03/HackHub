package it.unicam.hackhub.model.stato;

/** Il database salva solo questo enum; l'oggetto stato si ricostruisce da qui. */
public enum StatoHackathon {
    IN_ISCRIZIONE, IN_CORSO, IN_VALUTAZIONE, CONCLUSO;

    /** Piccolo Factory Method: sceglie la classe concreta dello stato. */
    public HackathonState creaStato() {
        return switch (this) {
            case IN_ISCRIZIONE -> new InIscrizioneState();
            case IN_CORSO -> new InCorsoState();
            case IN_VALUTAZIONE -> new InValutazioneState();
            case CONCLUSO -> new ConclusoState();
        };
    }
}
