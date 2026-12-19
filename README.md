# HackHub

Piattaforma per la gestione di hackathon.
Progetto di Ingegneria del Software, Università di Camerino, a.a. 2025/26.

## Gruppo
- Andrea Migliorelli
- Alice Spadoni

## Struttura
- `docs/` documenti del progetto: specifica e collezione Postman (`HackHub.postman_collection.json`)
- `models/` file Visual Paradigm (`HackHub.vpp`) con i modelli "Iterazione 1", "Iterazione 2" e "Iterazione 3"
- `hackhub/` codice Java delle iterazioni 1 e 2 (menù a riga di comando, repository in memoria)
- `hackhub-spring/` applicazione Spring Boot dell'iterazione 3 (API REST, JPA con database H2, Spring Security)

## Come avviare l'applicazione

Serve Java 21 o successivo.

**Spring Boot (iterazione 3)**, dalla cartella `hackhub-spring`:

```
./mvnw spring-boot:run        (su Windows: mvnw.cmd spring-boot:run)
```

Oppure da IntelliJ: tasto Run su `HackhubSpringApplication`.
L'applicazione risponde su `http://localhost:8080`. Il database H2 è in memoria: a ogni avvio riparte vuoto
e il `DataInitializer` carica i dati di prova.

**Java (iterazioni 1 e 2)**, dalla cartella `hackhub`: aprire il progetto in IntelliJ e avviare
`it.unicam.hackhub.cli.Main`.

**Test**, in tutte e due le cartelle:

```
mvn test
```

In `hackhub-spring/src/test/java/.../integrazione` ci sono i test di integrazione: avviano Spring con H2 e
provano tutti i service, con i percorsi principali e le alternative dei casi d'uso.

## Utenti di prova

Tutti hanno la password **`password123`**. Si accede con HTTP Basic (email e password).

| Email | Chi è | Ruolo |
|---|---|---|
| organizzatore@hackhub.it | Paola Neri, organizzatore (id staff 1) | STAFF |
| giudice@hackhub.it | Marco Gialli, giudice (id staff 2) | STAFF |
| mentore@hackhub.it | Sara Blu, mentore (id staff 3) | STAFF |
| mentore2@hackhub.it | Davide Viola, mentore libero (id staff 4) | STAFF |
| mario@hackhub.it | Mario Rossi, membro del team "Alfa" (id utente 1) | UTENTE |
| giulia@hackhub.it | Giulia Bianchi, senza team (id utente 2) | UTENTE |
| luca@hackhub.it | Luca Verdi, senza team (id utente 3) | UTENTE |

C'è anche l'hackathon "HackHub Winter" (id 1), in iscrizione, con le date calcolate dal giorno di avvio:
iscrizioni fino a oggi + 7, inizio a oggi + 10, fine a oggi + 12. Team da massimo 3 persone, premio 500 €.

## Endpoint

| Metodo | Percorso | Chi | Caso d'uso |
|---|---|---|---|
| GET | `/api/hackathon` | tutti, anche il Visitatore | UC01 Consulta hackathon |
| POST | `/api/auth/registrazione` | tutti | UC02 Registrati |
| GET | `/api/auth/accesso` | utente o staff | UC03 Accedi |
| POST | `/api/team` | utente | UC04 Crea team |
| POST | `/api/team/inviti` | utente con team | UC05 Invita utente |
| GET | `/api/inviti` | utente | UC06 Rispondi a invito (elenco) |
| POST | `/api/inviti/{id}/accetta` | utente invitato | UC06 Rispondi a invito |
| POST | `/api/inviti/{id}/rifiuta` | utente invitato | UC06 Rispondi a invito |
| POST | `/api/hackathon/{id}/iscrizione` | membro del team | UC07 Iscrivi team a hackathon |
| POST | `/api/hackathon/{id}/sottomissione` | membro del team | UC08 Invia sottomissione, UC09 Aggiorna sottomissione |
| POST | `/api/hackathon/{id}/richieste-supporto` | membro del team | UC10 Richiedi supporto |
| GET | `/api/staff/hackathon/{id}/sottomissioni` | staff dell'hackathon | UC11 Visualizza sottomissioni |
| POST | `/api/staff/hackathon` | staff (organizzatore) | UC12 Crea hackathon |
| POST | `/api/staff/hackathon/{id}/mentori/{idMentore}` | organizzatore | UC13 Aggiungi mentore |
| POST | `/api/staff/hackathon/{id}/vincitore/{idTeam}` | organizzatore | UC14 Proclama vincitore |
| GET | `/api/staff/hackathon/{id}/segnalazioni` | organizzatore | UC15 Gestisci segnalazione (elenco) |
| POST | `/api/staff/segnalazioni/{id}?squalifica=true\|false` | organizzatore | UC15 Gestisci segnalazione |
| GET | `/api/staff/hackathon/{id}/richieste-supporto` | mentore | UC16 Visualizza richieste di supporto |
| POST | `/api/staff/richieste-supporto/{id}/call` | mentore | UC17 Gestisci richiesta di supporto |
| POST | `/api/staff/hackathon/{id}/segnalazioni` | mentore | UC18 Segnala team |
| POST | `/api/staff/hackathon/{id}/sottomissioni/{sid}/valutazione` | giudice | UC19 Valuta sottomissione |
| POST | `/api/staff/tempo?data=AAAA-MM-GG` | staff (solo per la demo) | UC20 Tempo |

Il Tempo (UC20) aggiorna da solo lo stato degli hackathon ogni notte alle 00:05 (`AggiornaStatoScheduler`).
L'endpoint `/api/staff/tempo` serve solo nella demo, per far "scorrere il tempo" fino a una data.

Codici di errore: **400** dati non validi (per esempio date incoerenti o punteggio fuori da 0-10),
**401** credenziali sbagliate, **403** ruolo non autorizzato, **404** oggetto inesistente,
**409** operazione non permessa in quel momento (per esempio iscrizioni chiuse o team già iscritto).
Il corpo della risposta di errore è `{"errore": "messaggio"}`.

Esempio di corpo per `POST /api/staff/hackathon`:

```json
{
  "nome": "HackHub Spring 2027",
  "regolamento": "Team da massimo 4 persone. Codice originale.",
  "scadenzaIscrizioni": "2027-03-10",
  "dataInizio": "2027-03-12",
  "dataFine": "2027-03-14",
  "luogo": "Camerino",
  "premio": 1000,
  "dimensioneMaxTeam": 4,
  "idGiudice": 2,
  "idMentori": [3]
}
```

## Provare con Postman

1. Avviare `hackhub-spring`.
2. In Postman: Import, poi scegliere `docs/HackHub.postman_collection.json`.
3. Lanciare le cartelle in ordine, oppure tutta la collezione con "Run collection". Le cartelle seguono una
   demo completa: registrazione e accesso, team e inviti, creazione dell'hackathon, iscrizione, hackathon
   in corso (sottomissioni, supporto, segnalazioni), valutazione e proclamazione del vincitore.
   Per ogni caso d'uso ci sono il percorso principale e le alternative, e ogni richiesta controlla il codice di risposta.
4. Per rifare la demo da capo basta riavviare l'applicazione.

## Design pattern

- **State** (`model.stato`): l'hackathon ha un ciclo di vita a quattro stati (in iscrizione, in corso,
  in valutazione, concluso). Ogni stato è una classe (`InIscrizioneState`, `InCorsoState`,
  `InValutazioneState`, `ConclusoState`) che permette solo le operazioni consentite in quel momento;
  `Hackathon` delega allo stato corrente. Nel database si salva `StatoHackathon` e l'oggetto stato si
  ricostruisce dopo la lettura (`@PostLoad`).
- **Builder** (`HackathonBuilder`): crea un `Hackathon`, che ha molti parametri, in modo leggibile;
  i controlli di UC12 sono tutti in `build()`, così un hackathon non valido non può esistere.
- **Adapter** (`esterni.PagamentoAdapter`, `esterni.CalendarAdapter`): il sistema di pagamento e il
  calendario sono servizi esterni con interfacce che non controlliamo. I service usano le nostre interfacce
  `ServizioPagamento` e `ServizioCalendar`; gli adapter le traducono verso `SistemaPagamentoEsterno` e
  `CalendarEsterno`. Se cambia il fornitore si cambia solo l'adapter.

Inoltre il codice è diviso a strati: `model` (dominio), `repository` (accesso ai dati), `service`
(casi d'uso), `presentation` (controller REST e DTO).
