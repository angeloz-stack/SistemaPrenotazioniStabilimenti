package entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("GESTORE")
public class Gestore extends Utente {

    public Gestore() {
        super();
    }

    public Gestore(String nome, String cognome, String recapitoTelefonico, String email, String password) {
        super(nome, cognome, recapitoTelefonico, email, password);
    }
}
