package erp.uniaura.persistence.entities;

import erp.uniaura.infra.persistence.SqlServerBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "mensagemContato")
public class MensagemContato extends SqlServerBaseEntity {

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "telefone", length = 20)
    private String telefone;

    @Column(name = "assunto", nullable = false, length = 30)
    private String assunto;

    @Column(name = "mensagem", nullable = false, length = 5000)
    private String mensagem;

    @Column(name = "respondidaEm")
    private LocalDateTime respondidaEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "respondidaPorId", foreignKey = @ForeignKey(name = "fkMensagemContatoRespondidaPor"))
    private Usuario respondidaPor;

    @CreationTimestamp
    @Column(name = "criadoEm", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
}
