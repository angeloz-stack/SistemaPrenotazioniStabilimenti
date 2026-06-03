package controller;

import database.GestorePersistenza;
import entity.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ControllerStabilimento {

    public static final int OPERAZIONE_OK = 1;
    public static final int OPERAZIONE_FALLITA = 0;
    public static final int ERRORE_EMAIL_ESISTENTE = -1;
    public static final int ERRORE_CREDENTIALS = -2;
    public static final int ERRORE_OMBRELLONE_OCCUPATO = -3;
    public static final int ERRORE_SERVIZIO_ESAURITO = -4;
    public static final int ERRORE_TEMPO_SCADUTO = -5;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static int registraCliente(String nome, String cognome, String telefono, String email, String password) {
        if (nome.trim().isEmpty() || cognome.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
            return OPERAZIONE_FALLITA;
        }

        GestoreUtenti gu = new GestoreUtenti();
        if (gu.emailGiaRegistrata(email)) {
            return ERRORE_EMAIL_ESISTENTE;
        }

        boolean salvato = gu.registraCliente(nome, cognome, telefono, email, password);
        return salvato ? OPERAZIONE_OK : OPERAZIONE_FALLITA;
    }

    public static Utente login(String email, String password) {
        GestoreUtenti gu = new GestoreUtenti();
        return gu.login(email, password);
    }

    public static List<String[]> getOmbrelloniMappa(String dataStr) {
        LocalDate data;
        try {
            data = LocalDate.parse(dataStr, formatter);
        } catch (Exception e) {
            data = LocalDate.now();
        }

        GestorePersistenza gp = new GestorePersistenza();
        List<Ombrellone> tutti = gp.cercaPerCampi(Ombrellone.class, Map.of());
        // Ordina per numero
        tutti.sort(Comparator.comparingInt(Ombrellone::getNumero));

        GestorePrenotazioni gpren = new GestorePrenotazioni();
        List<String[]> res = new ArrayList<>();

        for (Ombrellone o : tutti) {
            boolean libero = gpren.isOmbrelloneLibero(o, data);
            res.add(new String[]{
                    o.getId().toString(),
                    String.valueOf(o.getNumero()),
                    String.valueOf(o.getRiga()),
                    String.valueOf(o.getColonna()),
                    o.getTipo().name(),
                    libero ? "LIBERO" : "OCCUPATO"
            });
        }
        return res;
    }

    public static List<String[]> getServiziDisponibili(String dataStr) {
        LocalDate data;
        try {
            data = LocalDate.parse(dataStr, formatter);
        } catch (Exception e) {
            data = LocalDate.now();
        }

        GestorePersistenza gp = new GestorePersistenza();
        List<ServizioAggiuntivo> tutti = gp.cercaPerCampi(ServizioAggiuntivo.class, Map.of());
        GestorePrenotazioni gpren = new GestorePrenotazioni();

        List<String[]> res = new ArrayList<>();
        for (ServizioAggiuntivo sa : tutti) {
            int disp = gpren.getDisponibilitaServizio(sa, data);
            
            // Tariffe per alta e bassa stagione
            List<TariffaServizioAggiuntivo> tariffe = gp.cercaPerCampo(TariffaServizioAggiuntivo.class, "servizio.id", sa.getId());
            double prezzoAlta = 0.0;
            double prezzoBassa = 0.0;
            for (TariffaServizioAggiuntivo tsa : tariffe) {
                if (tsa.getStagione() == TipoStagione.ALTA) {
                    prezzoAlta = tsa.getPrezzo();
                } else if (tsa.getStagione() == TipoStagione.BASSA) {
                    prezzoBassa = tsa.getPrezzo();
                }
            }

            res.add(new String[]{
                    sa.getId().toString(),
                    sa.getNome(),
                    String.valueOf(disp),
                    String.valueOf(prezzoAlta),
                    String.valueOf(prezzoBassa)
            });
        }
        return res;
    }

    public static int effettuaPrenotazione(Long clienteId, Long ombrelloneId, List<Long> serviziIds, String dataStr) {
        LocalDate data;
        try {
            data = LocalDate.parse(dataStr, formatter);
        } catch (Exception e) {
            return OPERAZIONE_FALLITA;
        }

        GestorePersistenza gp = new GestorePersistenza();
        Cliente c = gp.trovaPerId(Cliente.class, clienteId);
        Ombrellone o = gp.trovaPerId(Ombrellone.class, ombrelloneId);

        if (c == null || o == null) {
            return OPERAZIONE_FALLITA;
        }

        List<ServizioAggiuntivo> servizi = new ArrayList<>();
        for (Long sId : serviziIds) {
            ServizioAggiuntivo sa = gp.trovaPerId(ServizioAggiuntivo.class, sId);
            if (sa != null) {
                servizi.add(sa);
            }
        }

        GestorePrenotazioni gpren = new GestorePrenotazioni();
        boolean ok = gpren.effettuaPrenotazione(c, o, servizi, data);
        if (!ok) {
            // Verifica quale condizione è fallita
            if (!gpren.isOmbrelloneLibero(o, data)) {
                return ERRORE_OMBRELLONE_OCCUPATO;
            }
            for (ServizioAggiuntivo sa : servizi) {
                if (gpren.getDisponibilitaServizio(sa, data) < 1) {
                    return ERRORE_SERVIZIO_ESAURITO;
                }
            }
            return OPERAZIONE_FALLITA;
        }

        return OPERAZIONE_OK;
    }

    public static List<String[]> getPrenotazioniCliente(Long clienteId) {
        GestorePersistenza gp = new GestorePersistenza();
        List<Prenotazione> tutte = gp.cercaPerCampo(Prenotazione.class, "cliente.id", clienteId);
        // Ordina per data decrescente
        tutte.sort((p1, p2) -> p2.getData().compareTo(p1.getData()));

        List<String[]> res = new ArrayList<>();
        for (Prenotazione p : tutte) {
            StringBuilder serviziStr = new StringBuilder();
            for (int i = 0; i < p.getServiziAggiuntivi().size(); i++) {
                serviziStr.append(p.getServiziAggiuntivi().get(i).getNome());
                if (i < p.getServiziAggiuntivi().size() - 1) {
                    serviziStr.append(", ");
                }
            }

            res.add(new String[]{
                    p.getId().toString(),
                    p.getData().format(formatter),
                    "Ombrellone n. " + p.getOmbrellone().getNumero(),
                    serviziStr.toString(),
                    p.getStato()
            });
        }
        return res;
    }

    public static int annullaPrenotazione(Long prenotazioneId) {
        GestorePersistenza gp = new GestorePersistenza();
        Prenotazione p = gp.trovaPerId(Prenotazione.class, prenotazioneId);
        if (p == null) {
            return OPERAZIONE_FALLITA;
        }

        GestorePrenotazioni gpren = new GestorePrenotazioni();
        boolean ok = gpren.annullaPrenotazione(p);
        if (!ok) {
            if (!LocalDate.now().isBefore(p.getData())) {
                return ERRORE_TEMPO_SCADUTO;
            }
            return OPERAZIONE_FALLITA;
        }

        return OPERAZIONE_OK;
    }

    public static List<String[]> getPrenotazioniStabilimento() {
        GestorePersistenza gp = new GestorePersistenza();
        List<Prenotazione> tutte = gp.cercaPerCampi(Prenotazione.class, Map.of());
        tutte.sort((p1, p2) -> p2.getData().compareTo(p1.getData()));

        List<String[]> res = new ArrayList<>();
        for (Prenotazione p : tutte) {
            StringBuilder serviziStr = new StringBuilder();
            for (int i = 0; i < p.getServiziAggiuntivi().size(); i++) {
                serviziStr.append(p.getServiziAggiuntivi().get(i).getNome());
                if (i < p.getServiziAggiuntivi().size() - 1) {
                    serviziStr.append(", ");
                }
            }

            res.add(new String[]{
                    p.getId().toString(),
                    p.getData().format(formatter),
                    p.getCliente().getEmail(),
                    String.valueOf(p.getOmbrellone().getNumero()),
                    serviziStr.toString(),
                    p.getStato()
            });
        }
        return res;
    }

    public static Map<String, Object> getStatisticheMonitoraggio() {
        GestorePersistenza gp = new GestorePersistenza();
        List<Prenotazione> tutte = gp.cercaPerCampi(Prenotazione.class, Map.of());
        
        int totaleAttive = 0;
        int totaleAnnullate = 0;
        Map<String, Integer> serviziFrequenza = new HashMap<>();

        for (Prenotazione p : tutte) {
            if (p.getStato().equals("PRENOTATA")) {
                totaleAttive++;
                for (ServizioAggiuntivo sa : p.getServiziAggiuntivi()) {
                    serviziFrequenza.put(sa.getNome(), serviziFrequenza.getOrDefault(sa.getNome(), 0) + 1);
                }
            } else {
                totaleAnnullate++;
            }
        }

        // Calcola tasso occupazione oggi
        List<Ombrellone> ombrelloni = gp.cercaPerCampi(Ombrellone.class, Map.of());
        int totOmbrelloni = Math.max(1, ombrelloni.size());
        
        Map<String, Object> campiOggi = new HashMap<>();
        campiOggi.put("data", LocalDate.now());
        campiOggi.put("stato", "PRENOTATA");
        List<Prenotazione> prenotateOggi = gp.cercaPerCampi(Prenotazione.class, campiOggi);
        double tassoOccupazione = ((double) prenotateOggi.size() / totOmbrelloni) * 100;

        // Servizio più richiesto
        String servizioTop = "Nessuno";
        int maxFreq = 0;
        for (Map.Entry<String, Integer> entry : serviziFrequenza.entrySet()) {
            if (entry.getValue() > maxFreq) {
                maxFreq = entry.getValue();
                servizioTop = entry.getKey() + " (" + entry.getValue() + " richieste)";
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalePrenotazioniAttive", totaleAttive);
        stats.put("totalePrenotazioniAnnullate", totaleAnnullate);
        stats.put("tassoOccupazioneOggi", String.format(Locale.ITALIAN, "%.1f%%", tassoOccupazione));
        stats.put("servizioPiuRichiesto", servizioTop);

        return stats;
    }

    public static int configuraStabilimento(String nome, int righe, int colonne) {
        if (nome.trim().isEmpty() || righe <= 0 || colonne <= 0) {
            return OPERAZIONE_FALLITA;
        }

        GestorePersistenza gp = new GestorePersistenza();
        List<Stabilimento> stabList = gp.cercaPerCampi(Stabilimento.class, Map.of());
        
        Stabilimento s;
        if (stabList.isEmpty()) {
            s = new Stabilimento(nome, righe, colonne);
            gp.salva(s);
        } else {
            s = stabList.get(0);
            s.setNome(nome);
            s.setRighe(righe);
            s.setColonne(colonne);
            gp.aggiorna(s);
        }

        // Se cambiano righe o colonne, rigeneriamo gli ombrelloni!
        // Per semplicità, eliminiamo i vecchi ombrelloni e ne ricreiamo di nuovi.
        List<Ombrellone> vecchi = gp.cercaPerCampi(Ombrellone.class, Map.of());
        for (Ombrellone o : vecchi) {
            gp.elimina(Ombrellone.class, o.getId());
        }

        int numero = 1;
        for (int r = 1; r <= righe; r++) {
            TipoOmbrellone tipo;
            if (r == 1) {
                tipo = TipoOmbrellone.PRIMA_FILA;
            } else if (r == righe) {
                tipo = TipoOmbrellone.ULTIMA_FILA;
            } else {
                tipo = TipoOmbrellone.FILA_INTERMEDIA;
            }

            for (int c = 1; c <= colonne; c++) {
                Ombrellone o = new Ombrellone(numero, r, c, tipo);
                gp.salva(o);
                numero++;
            }
        }

        return OPERAZIONE_OK;
    }

    public static String[] getInfoStabilimento() {
        GestorePersistenza gp = new GestorePersistenza();
        List<Stabilimento> stabList = gp.cercaPerCampi(Stabilimento.class, Map.of());
        if (stabList.isEmpty()) {
            return null;
        }
        Stabilimento s = stabList.get(0);
        return new String[]{
                s.getNome(),
                String.valueOf(s.getRighe()),
                String.valueOf(s.getColonne())
        };
    }

    public static int impostaTariffaOmbrellone(String tipoStr, String stagioneStr, double prezzo) {
        TipoOmbrellone tipo = TipoOmbrellone.valueOf(tipoStr);
        TipoStagione stagione = TipoStagione.valueOf(stagioneStr);

        GestorePersistenza gp = new GestorePersistenza();
        Map<String, Object> campi = new HashMap<>();
        campi.put("tipo", tipo);
        campi.put("stagione", stagione);

        TariffaOmbrellone t = gp.cercaPrimoPerCampi(TariffaOmbrellone.class, campi);
        if (t == null) {
            t = new TariffaOmbrellone(tipo, stagione, prezzo);
            gp.salva(t);
        } else {
            t.setPrezzo(prezzo);
            gp.aggiorna(t);
        }
        return OPERAZIONE_OK;
    }

    public static int impostaTariffaServizio(Long servizioId, String stagioneStr, double prezzo) {
        TipoStagione stagione = TipoStagione.valueOf(stagioneStr);

        GestorePersistenza gp = new GestorePersistenza();
        ServizioAggiuntivo sa = gp.trovaPerId(ServizioAggiuntivo.class, servizioId);
        if (sa == null) {
            return OPERAZIONE_FALLITA;
        }

        Map<String, Object> campi = new HashMap<>();
        campi.put("servizio.id", servizioId);
        campi.put("stagione", stagione);

        TariffaServizioAggiuntivo t = gp.cercaPrimoPerCampi(TariffaServizioAggiuntivo.class, campi);
        if (t == null) {
            t = new TariffaServizioAggiuntivo(sa, stagione, prezzo);
            gp.salva(t);
        } else {
            t.setPrezzo(prezzo);
            gp.aggiorna(t);
        }
        return OPERAZIONE_OK;
    }
}
