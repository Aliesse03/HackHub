package it.unicam.hackhub.esterni;

/**
 * Adaptee: simula la libreria del sistema di pagamento esterno.
 * Ha un'interfaccia diversa dalla nostra e NON possiamo modificarla.
 */
public class SistemaPagamentoEsterno {
    public String eseguiBonifico(String beneficiario, long importoCentesimi, String causale) {
        System.out.println("[PAGAMENTO] " + importoCentesimi + " centesimi a " + beneficiario + " - " + causale);
        return "TRX-" + System.nanoTime();
    }
}