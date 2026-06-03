package entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Prenotazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate data;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "ombrellone_id", nullable = false)
    private Ombrellone ombrellone;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "prenotazione_servizio",
            joinColumns = @JoinColumn(name = "prenotazione_id"),
            inverseJoinColumns = @JoinColumn(name = "servizio_id")
    )
    private List<ServizioAggiuntivo> serviziAggiuntivi = new ArrayList<>();

    private String stato; // "PRENOTATA", "ANNULLATA"

    public Prenotazione() {
    }

    public Prenotazione(LocalDate data, Cliente cliente, Ombrellone ombrellone, String stato) {
        this.data = data;
        this.cliente = cliente;
        this.ombrellone = ombrellone;
        this.stato = stato;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Ombrellone getOmbrellone() {
        return ombrellone;
    }

    public void setOmbrellone(Ombrellone ombrellone) {
        this.ombrellone = ombrellone;
    }

    public List<ServizioAggiuntivo> getServiziAggiuntivi() {
        return serviziAggiuntivi;
    }

    public void setServiziAggiuntivi(List<ServizioAggiuntivo> serviziAggiuntivi) {
        this.serviziAggiuntivi = serviziAggiuntivi;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    @Override
    public String toString() {
        return "Prenotazione{" +
                "id=" + id +
                ", data=" + data +
                ", cliente=" + (cliente != null ? cliente.getEmail() : null) +
                ", ombrellone=" + (ombrellone != null ? ombrellone.getNumero() : null) +
                ", stato='" + stato + '\'' +
                '}';
    }
}
