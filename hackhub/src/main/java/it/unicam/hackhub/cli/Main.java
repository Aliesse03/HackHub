package it.unicam.hackhub.cli;

import it.unicam.hackhub.esterni.PagamentoAdapter;
import it.unicam.hackhub.esterni.SistemaPagamentoEsterno;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.memoria.*;
import it.unicam.hackhub.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // 1. creo i repository in memoria e i service
        var hackathonRepo = new InMemoryHackathonRepository();
        var staffRepo = new InMemoryStaffRepository();
        var utenteRepo = new InMemoryUtenteRepository();
        var teamRepo = new InMemoryTeamRepository();
        var invitoRepo = new InMemoryInvitoRepository();
        var hackathonService = new HackathonService(hackathonRepo, staffRepo);
        var teamService = new TeamService(teamRepo, utenteRepo, invitoRepo);
        var iscrizioneService = new IscrizioneService(hackathonRepo, utenteRepo);
        // iterazione 2
        var sottomissioneService = new SottomissioneService(hackathonRepo, utenteRepo);
        var aggiornaStatoService = new AggiornaStatoService(hackathonRepo);
        var valutazioneService = new ValutazioneService(hackathonRepo, staffRepo);
        var vincitoreService = new VincitoreService(hackathonRepo, teamRepo,
                new PagamentoAdapter(new SistemaPagamentoEsterno())); // pattern Adapter

        // 2. dati di prova
        MembroStaff org = staffRepo.save(new MembroStaff("Anna", "Rossi", "anna@hackhub.it", "pw"));
        MembroStaff giu = staffRepo.save(new MembroStaff("Marco", "Bianchi", "marco@hackhub.it", "pw"));
        MembroStaff men = staffRepo.save(new MembroStaff("Sara", "Verdi", "sara@hackhub.it", "pw"));
        Utente u1 = utenteRepo.save(new Utente("Paolo", "Neri", "paolo@mail.it", "pw"));
        utenteRepo.save(new Utente("Giulia", "Blu", "giulia@mail.it", "pw"));

        // "oggi" per il sistema: cambia con la voce "Simula data" (UC20, l'attore è il Tempo)
        LocalDate oggi = LocalDate.now();

        // 3. menù
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\nOggi: " + oggi);
            System.out.println("1) Consulta hackathon 2) Crea hackathon 3) Crea team 4) Iscrivi team");
            System.out.println("5) Invia sottomissione 6) Simula data 7) Visualizza sottomissioni (giudice)");
            System.out.println("8) Valuta sottomissione (giudice) 9) Proclama vincitore (organizzatore) 0) Esci");
            String scelta = in.nextLine();
            try {
                switch (scelta) {
                    case "1" -> hackathonService.consultaHackathon().forEach(h ->
                            System.out.println(h.getId() + " - " + h.getNome() + " (" + h.getStato().getNome() + ")"
                                    + (h.getVincitore() != null ? " - vincitore: " + h.getVincitore().getNome() : "")));
                    case "2" -> {
                        System.out.print("Nome: ");
                        String nome = in.nextLine();
                        Hackathon h = hackathonService.creaHackathon(org.getId(), new CreaHackathonRequest(
                                nome, "Regolamento", oggi.plusDays(10), oggi.plusDays(20),
                                oggi.plusDays(22), "Camerino", new BigDecimal("1000"), 4,
                                giu.getId(), List.of(men.getId())));
                        System.out.println("Creato hackathon " + h.getId() + ": iscrizioni fino al "
                                + h.getScadenzaIscrizioni() + ", dal " + h.getDataInizio() + " al " + h.getDataFine());
                    }
                    case "3" -> {
                        System.out.print("Nome del team: ");
                        System.out.println("Creato team " + teamService.creaTeam(u1.getId(), in.nextLine()).getId());
                    }
                    case "4" -> {
                        System.out.print("Id hackathon: ");
                        iscrizioneService.iscriviTeam(u1.getId(), Long.parseLong(in.nextLine()), oggi);
                        System.out.println("Team iscritto");
                    }
                    case "5" -> { // UC08 e UC09
                        System.out.print("Id hackathon: ");
                        Long idH = Long.parseLong(in.nextLine());
                        System.out.print("Descrizione: ");
                        String descrizione = in.nextLine();
                        System.out.print("Link: ");
                        String link = in.nextLine();
                        sottomissioneService.inviaSottomissione(u1.getId(), idH, descrizione, link);
                        System.out.println("Sottomissione inviata");
                    }
                    case "6" -> { // UC20
                        System.out.print("Nuova data (AAAA-MM-GG): ");
                        oggi = LocalDate.parse(in.nextLine());
                        aggiornaStatoService.aggiornaTutti(oggi);
                        System.out.println("Stati degli hackathon aggiornati al " + oggi);
                    }
                    case "7" -> { // UC11
                        System.out.print("Id hackathon: ");
                        valutazioneService.visualizzaSottomissioni(giu.getId(), Long.parseLong(in.nextLine()))
                                .forEach(s -> System.out.println(s.getId() + " - team " + s.getTeam().getNome()
                                        + " (id " + s.getTeam().getId() + "): " + s.getDescrizione() + " " + s.getLink()
                                        + (s.isValutata() ? " - punteggio " + s.getValutazione().getPunteggio() : " - da valutare")));
                    }
                    case "8" -> { // UC19
                        System.out.print("Id hackathon: ");
                        Long idH = Long.parseLong(in.nextLine());
                        System.out.print("Id sottomissione: ");
                        Long idS = Long.parseLong(in.nextLine());
                        System.out.print("Giudizio: ");
                        String giudizio = in.nextLine();
                        System.out.print("Punteggio (0-10): ");
                        int punteggio = Integer.parseInt(in.nextLine());
                        valutazioneService.valuta(giu.getId(), idH, idS, giudizio, punteggio);
                        System.out.println("Valutazione registrata");
                    }
                    case "9" -> { // UC14
                        System.out.print("Id hackathon: ");
                        Long idH = Long.parseLong(in.nextLine());
                        System.out.print("Id team vincitore: ");
                        vincitoreService.proclamaVincitore(org.getId(), idH, Long.parseLong(in.nextLine()));
                        System.out.println("Vincitore proclamato e premio erogato");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Scelta non valida");
                }
            } catch (RuntimeException e) {
                System.out.println("Errore: " + e.getMessage()); // le sequenze alternative dei UC
            }
        }
    }
}
