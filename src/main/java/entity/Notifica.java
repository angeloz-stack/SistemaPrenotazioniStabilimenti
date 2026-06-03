package entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Notifica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    private String messaggio;
    private LocalDateTime dataInvio;

    public Notifica() {
    }

    public Notifica(Cliente cliente, String messaggio, LocalDateTime dataInvio) {
        this.cliente = cliente;
        this.messaggio = messaggio;
        this.dataInvio = dataInvio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public void setMessaggio(String messaggio) {
        this.messaggio = messaggio;
    }

    public LocalDateTime getDataInvio() {
        return dataInvio;
    }

    public void setDataInvio(LocalDateTime dataInvio) {
        this.dataInvio = dataInvio;
    }

    @Override
    public String toString() {
        return "Notifica{" +
                "id=" + id +
                ", cliente=" + (cliente != null ? cliente.getEmail() : null) +
                ", messaggio='" + messaggio + '\'' +
                ", dataInvio=" + dataInvio +
                '}';
    }
}
