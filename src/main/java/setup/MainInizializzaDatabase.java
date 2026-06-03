package setup;

import controller.ControllerStabilimento;
import database.GestorePersistenza;
import entity.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainInizializzaDatabase {

    public static void main(String[] args) {
        System.out.println("=== INIZIO INIZIALIZZAZIONE DATABASE ===");

        GestorePersistenza gp = new GestorePersistenza();

        // 1. Configurazione dello stabilimento (genera anche gli ombrelloni)
        System.out.println("Configurazione stabilimento 'Bagni Sole' (5 righe, 10 colonne)...");
        ControllerStabilimento.configuraStabilimento("Bagni Sole", 5, 10);

        // 2. Creazione Utenti di test
        System.out.println("Registrazione cliente di test (cliente@test.it / password)...");
        ControllerStabilimento.registraCliente("Mario", "Rossi", "3331122334", "cliente@test.it", "password");

        System.out.println("Registrazione gestore di test (gestore@test.it / password)...");
        Gestore g = new Gestore("Antonio", "Napoletano", "081998877", "gestore@test.it", "password");
        gp.salva(g);

        // 3. Creazione Servizi Aggiuntivi
        System.out.println("Inserimento servizi aggiuntivi...");
        ServizioAggiuntivo lettino = new ServizioAggiuntivo("Lettino supplementare", 50);
        ServizioAggiuntivo cabina = new ServizioAggiuntivo("Cabina privata", 10);
        gp.salva(lettino);
        gp.salva(cabina);

        // 4. Definizione Tariffe Ombrelloni
        System.out.println("Definizione tariffe ombrelloni...");
        ControllerStabilimento.impostaTariffaOmbrellone("PRIMA_FILA", "ALTA", 30.0);
        ControllerStabilimento.impostaTariffaOmbrellone("PRIMA_FILA", "BASSA", 20.0);
        ControllerStabilimento.impostaTariffaOmbrellone("FILA_INTERMEDIA", "ALTA", 25.0);
        ControllerStabilimento.impostaTariffaOmbrellone("FILA_INTERMEDIA", "BASSA", 15.0);
        ControllerStabilimento.impostaTariffaOmbrellone("ULTIMA_FILA", "ALTA", 20.0);
        ControllerStabilimento.impostaTariffaOmbrellone("ULTIMA_FILA", "BASSA", 12.0);

        // 5. Definizione Tariffe Servizi
        System.out.println("Definizione tariffe servizi...");
        ControllerStabilimento.impostaTariffaServizio(lettino.getId(), "ALTA", 7.0);
        ControllerStabilimento.impostaTariffaServizio(lettino.getId(), "BASSA", 4.0);
        ControllerStabilimento.impostaTariffaServizio(cabina.getId(), "ALTA", 15.0);
        ControllerStabilimento.impostaTariffaServizio(cabina.getId(), "BASSA", 8.0);

        // 6. Creazione alcune Prenotazioni di test
        System.out.println("Inserimento prenotazioni di test...");
        List<Cliente> clienti = gp.cercaPerCampo(Cliente.class, "email", "cliente@test.it");
        if (!clienti.isEmpty()) {
            Cliente cliente = clienti.get(0);
            
            // Ombrellone n. 5 per oggi
            List<Ombrellone> o5List = gp.cercaPerCampo(Ombrellone.class, "numero", 5);
            if (!o5List.isEmpty()) {
                Ombrellone o5 = o5List.get(0);
                List<Long> serviziIds = new ArrayList<>();
                serviziIds.add(lettino.getId());
                
                String oggiStr = LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                ControllerStabilimento.effettuaPrenotazione(cliente.getId(), o5.getId(), serviziIds, oggiStr);
                System.out.println("Prenotazione di test registrata per oggi su Ombrellone n. 5.");
            }

            // Ombrellone n. 10 per domani
            List<Ombrellone> o10List = gp.cercaPerCampo(Ombrellone.class, "numero", 10);
            if (!o10List.isEmpty()) {
                Ombrellone o10 = o10List.get(0);
                List<Long> serviziIds = new ArrayList<>();
                serviziIds.add(cabina.getId());
                
                String domaniStr = LocalDate.now().plusDays(1).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                ControllerStabilimento.effettuaPrenotazione(cliente.getId(), o10.getId(), serviziIds, domaniStr);
                System.out.println("Prenotazione di test registrata per domani su Ombrellone n. 10.");
            }
        }

        System.out.println("=== FINE INIZIALIZZAZIONE DATABASE ===");
        System.exit(0);
    }
}
