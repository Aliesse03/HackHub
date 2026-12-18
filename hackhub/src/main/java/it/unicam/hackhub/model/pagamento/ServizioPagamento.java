package it.unicam.hackhub.model.pagamento;

import it.unicam.hackhub.model.Team;

import java.math.BigDecimal;

/** Target dell'Adapter: l'interfaccia che serve al NOSTRO sistema. */
public interface ServizioPagamento {
    void erogaPremio(Team team, BigDecimal importoEuro);
}