package entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("CLIENTE")
public class Cliente extends Utente {

    @OneToMany(mappedBy = "cliente")
    private List<Prenotazione> prenotazioni = new ArrayList<>();

    public Cliente() {
        super();
    }

    public Cliente(String nome, String cognome, String recapitoTelefonico, String email, String password) {
        super(nome, cognome, recapitoTelefonico, email, password);
    }

    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    public void setPrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }
}
