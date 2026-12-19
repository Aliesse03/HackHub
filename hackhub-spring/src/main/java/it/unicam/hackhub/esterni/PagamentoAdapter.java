package it.unicam.hackhub.esterni;

import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.pagamento.ServizioPagamento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Adapter: implementa la nostra interfaccia traducendo verso quella esterna. */
@Component
public class PagamentoAdapter implements ServizioPagamento {
    private final SistemaPagamentoEsterno esterno;

    public PagamentoAdapter(SistemaPagamentoEsterno esterno) {
        this.esterno = esterno;
    }

    @Override
    public void erogaPremio(Team team, BigDecimal importoEuro) {
        long centesimi = importoEuro.movePointRight(2).longValueExact(); // euro -> centesimi
        esterno.eseguiBonifico(team.getNome(), centesimi, "Premio hackathon HackHub");
    }
}