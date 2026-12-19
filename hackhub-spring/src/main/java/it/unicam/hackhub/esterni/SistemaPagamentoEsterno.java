package it.unicam.hackhub.esterni;

import org.springframework.stereotype.Component;

/**
 * Adaptee: simula la libreria del sistema di pagamento esterno.
 * Ha un'interfaccia diversa dalla nostra e NON possiamo modificarla.
 */
@Component
public class SistemaPagamentoEsterno {
    public String eseguiBonifico(String beneficiario, long importoCentesimi, String causale) {
        System.out.println("[PAGAMENTO] " + importoCentesimi + " centesimi a " + beneficiario + " - " + causale);
        return "TRX-" + System.nanoTime();
    }
}