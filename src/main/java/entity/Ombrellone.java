package entity;

import jakarta.persistence.*;

@Entity
public class Ombrellone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int numero;
    private int riga;
    private int colonna;

    @Enumerated(EnumType.STRING)
    private TipoOmbrellone tipo;

    public Ombrellone() {
    }

    public Ombrellone(int numero, int riga, int colonna, TipoOmbrellone tipo) {
        this.numero = numero;
        this.riga = riga;
        this.colonna = colonna;
        this.tipo = tipo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getRiga() {
        return riga;
    }

    public void setRiga(int riga) {
        this.riga = riga;
    }

    public int getColonna() {
        return colonna;
    }

    public void setColonna(int colonna) {
        this.colonna = colonna;
    }

    public TipoOmbrellone getTipo() {
        return tipo;
    }

    public void setTipo(TipoOmbrellone tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "Ombrellone{" +
                "id=" + id +
                ", numero=" + numero +
                ", riga=" + riga +
                ", colonna=" + colonna +
                ", tipo=" + tipo +
                '}';
    }
}
