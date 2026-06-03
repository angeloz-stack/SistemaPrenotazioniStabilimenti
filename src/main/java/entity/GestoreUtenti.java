package entity;

import database.GestorePersistenza;
import java.util.List;

public class GestoreUtenti {

    private GestorePersistenza gp;

    public GestoreUtenti() {
        this.gp = new GestorePersistenza();
    }

    public boolean registraCliente(String nome, String cognome, String telefono, String email, String password) {
        if (emailGiaRegistrata(email)) {
            return false;
        }
        Cliente nuovoCliente = new Cliente(nome, cognome, telefono, email, password);
        return gp.salva(nuovoCliente);
    }

    public Utente login(String email, String password) {
        List<Utente> utenti = gp.cercaPerCampo(Utente.class, "email", email);
        if (utenti.isEmpty()) {
            return null;
        }
        Utente utente = utenti.get(0);
        if (utente.getPassword().equals(password)) {
            return utente;
        }
        return null;
    }

    public boolean emailGiaRegistrata(String email) {
        List<Utente> utenti = gp.cercaPerCampo(Utente.class, "email", email);
        return !utenti.isEmpty();
    }
}
