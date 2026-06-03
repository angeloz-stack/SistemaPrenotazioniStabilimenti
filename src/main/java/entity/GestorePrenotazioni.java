package entity;

import database.GestorePersistenza;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestorePrenotazioni {

    private GestorePersistenza gp;

    public GestorePrenotazioni() {
        this.gp = new GestorePersistenza();
    }

    public boolean isOmbrelloneLibero(Ombrellone o, LocalDate data) {
        Map<String, Object> campi = new HashMap<>();
        campi.put("ombrellone.id", o.getId());
        campi.put("data", data);
        campi.put("stato", "PRENOTATA");

        List<Prenotazione> prenotazioni = gp.cercaPerCampi(Prenotazione.class, campi);
        return prenotazioni.isEmpty();
    }

    public int getDisponibilitaServizio(ServizioAggiuntivo servizio, LocalDate data) {
        // Calcola quante volte questo servizio è stato prenotato per questa data
        Map<String, Object> campi = new HashMap<>();
        campi.put("data", data);
        campi.put("stato", "PRENOTATA");

        List<Prenotazione> prenotazioniAttive = gp.cercaPerCampi(Prenotazione.class, campi);
        int giaPrenotati = 0;
        for (Prenotazione p : prenotazioniAttive) {
            for (ServizioAggiuntivo sa : p.getServiziAggiuntivi()) {
                if (sa.getId().equals(servizio.getId())) {
                    giaPrenotati++;
                }
            }
        }

        return Math.max(0, servizio.getDisponibilitaMassima() - giaPrenotati);
    }

    public boolean effettuaPrenotazione(Cliente cliente, Ombrellone ombrellone, List<ServizioAggiuntivo> servizi, LocalDate data) {
        // Controllo se l'ombrellone è libero
        if (!isOmbrelloneLibero(ombrellone, data)) {
            return false;
        }

        // Controllo disponibilità servizi
        for (ServizioAggiuntivo sa : servizi) {
            if (getDisponibilitaServizio(sa, data) < 1) {
                return false;
            }
        }

        // Creazione prenotazione
        Prenotazione p = new Prenotazione(data, cliente, ombrellone, "PRENOTATA");
        p.setServiziAggiuntivi(servizi);

        boolean esito = gp.salva(p);

        if (esito) {
            // Invio notifica
            inviaNotifica(cliente, "Conferma Prenotazione: Ombrellone n. " + ombrellone.getNumero() + " per il giorno " + data);
        }

        return esito;
    }

    public boolean annullaPrenotazione(Prenotazione prenotazione) {
        if (!prenotazione.getStato().equals("PRENOTATA")) {
            return false;
        }

        // Limite temporale: annullabile solo fino al giorno prima
        if (!LocalDate.now().isBefore(prenotazione.getData())) {
            return false;
        }

        prenotazione.setStato("ANNULLATA");
        Prenotazione pAggiornata = gp.aggiorna(prenotazione);

        if (pAggiornata != null) {
            inviaNotifica(prenotazione.getCliente(), "Annullamento Prenotazione: Ombrellone n. " +
                    prenotazione.getOmbrellone().getNumero() + " per il giorno " + prenotazione.getData());
            return true;
        }

        return false;
    }

    public void inviaNotifica(Cliente cliente, String messaggio) {
        Notifica n = new Notifica(cliente, messaggio, LocalDateTime.now());
        gp.salva(n);
        // Stampa a console simulando la consegna al cliente
        System.out.println("[NOTIFICA CLIENTE - " + cliente.getEmail() + "]: " + messaggio);
    }
}
