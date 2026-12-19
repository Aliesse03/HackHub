package it.unicam.hackhub.model.stato;

public class ConclusoState extends AbstractHackathonState {

    @Override
    public String getNome() { return "concluso"; }

    @Override
    public StatoHackathon getTipo() { return StatoHackathon.CONCLUSO; }
}