package entity;

import jakarta.persistence.*;

@Entity
public class TariffaOmbrellone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoOmbrellone tipo;

    @Enumerated(EnumType.STRING)
    private TipoStagione stagione;

    private double prezzo;

    public TariffaOmbrellone() {
    }

    public TariffaOmbrellone(TipoOmbrellone tipo, TipoStagione stagione, double prezzo) {
        this.tipo = tipo;
        this.stagione = stagione;
        this.prezzo = prezzo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoOmbrellone getTipo() {
        return tipo;
    }

    public void setTipo(TipoOmbrellone tipo) {
        this.tipo = tipo;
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
        return "TariffaOmbrellone{" +
                "id=" + id +
                ", tipo=" + tipo +
                ", stagione=" + stagione +
                ", prezzo=" + prezzo +
                '}';
    }
}
