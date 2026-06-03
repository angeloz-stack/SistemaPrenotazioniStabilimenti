package entity;

import jakarta.persistence.*;

@Entity
public class TariffaServizioAggiuntivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "servizio_id")
    private ServizioAggiuntivo servizio;

    @Enumerated(EnumType.STRING)
    private TipoStagione stagione;

    private double prezzo;

    public TariffaServizioAggiuntivo() {
    }

    public TariffaServizioAggiuntivo(ServizioAggiuntivo servizio, TipoStagione stagione, double prezzo) {
        this.servizio = servizio;
        this.stagione = stagione;
        this.prezzo = prezzo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ServizioAggiuntivo getServizio() {
        return servizio;
    }

    public void setServizio(ServizioAggiuntivo servizio) {
        this.servizio = servizio;
    }

    public TipoStagione getStagione() {
        return stagione;
    }

    public void setStagione(TipoStagione stagione) {
        this.stagione = stagione;
    }

    public double getPrezzo() {
        return prezzo;
    }

    public void setPrezzo(double prezzo) {
        this.prezzo = prezzo;
    }

    @Override
    public String toString() {
        return "TariffaServizioAggiuntivo{" +
                "id=" + id +
                ", servizio=" + (servizio != null ? servizio.getNome() : null) +
                ", stagione=" + stagione +
                ", prezzo=" + prezzo +
                '}';
    }
}
