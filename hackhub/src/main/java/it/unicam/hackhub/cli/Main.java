package it.unicam.hackhub.cli;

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

        // 2. dati di prova
        MembroStaff org = staffRepo.save(new MembroStaff("Anna", "Rossi", "anna@hackhub.it", "pw"));
        MembroStaff giu = staffRepo.save(new MembroStaff("Marco", "Bianchi", "marco@hackhub.it", "pw"));
        MembroStaff men = staffRepo.save(new MembroStaff("Sara", "Verdi", "sara@hackhub.it", "pw"));
        Utente u1 = utenteRepo.save(new Utente("Paolo", "Neri", "paolo@mail.it", "pw"));
        utenteRepo.save(new Utente("Giulia", "Blu", "giulia@mail.it", "pw"));

        // 3. menù
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n1) Consulta hackathon 2) Crea hackathon 3) Crea team 4) Iscrivi team 0) Esci");
            String scelta = in.nextLine();
            try {
                switch (scelta) {
                    case "1" -> hackathonService.consultaHackathon().forEach(h ->
                            System.out.println(h.getId() + " - " + h.getNome() + " (" + h.getStato().getNome() + ")"));
                    case "2" -> {
                        System.out.print("Nome: ");
                        String nome = in.nextLine();
                        Hackathon h = hackathonService.creaHackathon(org.getId(), new CreaHackathonRequest(
                                nome, "Regolamento", LocalDate.now().plusDays(10), LocalDate.now().plusDays(20),
                                LocalDate.now().plusDays(22), "Camerino", new BigDecimal("1000"), 4,
                                giu.getId(), List.of(men.getId())));
                        System.out.println("Creato hackathon " + h.getId());
                    }
                    case "3" -> {
                        System.out.print("Nome del team: ");
                        System.out.println("Creato team " + teamService.creaTeam(u1.getId(), in.nextLine()).getId());
                    }
                    case "4" -> {
                        System.out.print("Id hackathon: ");
                        iscrizioneService.iscriviTeam(u1.getId(), Long.parseLong(in.nextLine()), LocalDate.now());
                        System.out.println("Team iscritto");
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
