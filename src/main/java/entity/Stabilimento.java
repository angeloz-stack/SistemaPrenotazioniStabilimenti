package entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Stabilimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private int righe;
    private int colonne;

    public Stabilimento() {
    }

    public Stabilimento(String nome, int righe, int colonne) {
        this.nome = nome;
        this.righe = righe;
        this.colonne = colonne;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getRighe() {
        return righe;
    }

    public void setRighe(int righe) {
        this.righe = righe;
    }

    public int getColonne() {
        return colonne;
    }

    public void setColonne(int colonne) {
        this.colonne = colonne;
    }

    @Override
    public String toString() {
        return "Stabilimento{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", righe=" + righe +
                ", colonne=" + colonne +
                '}';
    }
}
