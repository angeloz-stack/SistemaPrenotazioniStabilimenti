package entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ServizioAggiuntivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private int disponibilitaMassima;

    public ServizioAggiuntivo() {
    }

    public ServizioAggiuntivo(String nome, int disponibilitaMassima) {
        this.nome = nome;
        this.disponibilitaMassima = disponibilitaMassima;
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

    public int getDisponibilitaMassima() {
        return disponibilitaMassima;
    }

    public void setDisponibilitaMassima(int disponibilitaMassima) {
        this.disponibilitaMassima = disponibilitaMassima;
    }

    @Override
    public String toString() {
        return "ServizioAggiuntivo{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", disponibilitaMassima=" + disponibilitaMassima +
                '}';
    }
}
