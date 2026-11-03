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
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "manifestacao")
public class Manifestacao extends SqlServerBaseEntity {

    @Column(name = "protocolo", nullable = false, unique = true, length = 30)
    private String protocolo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autorId", foreignKey = @ForeignKey(name = "fkManifestacaoAutor"))
    private Usuario autor;

    @Column(name = "nomeSolicitante", length = 150)
    private String nomeSolicitante;

    @Column(name = "cpfSolicitante", length = 14)
    private String cpfSolicitante;

    @Column(name = "emailSolicitante", length = 150)
    private String emailSolicitante;

    @Column(name = "telefoneSolicitante", length = 20)
    private String telefoneSolicitante;

    @Column(name = "anonima", nullable = false)
    private Boolean anonima;
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoManifestacao tipo;

    @Column(name = "assunto", nullable = false, length = 200)
    private String assunto;

    @Column(name = "descricao", nullable = false, length = 20000)
    private String descricao;

    @Column(name = "setor", length = 120)
    private String setor;

    @Column(name = "status", nullable = false, length = 20)
    private StatusManifestacao status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavelId", foreignKey = @ForeignKey(name = "fkManifestacaoResponsavel"))
    private Usuario responsavel;

    @Column(name = "prazoResposta")
    private LocalDate prazoResposta;

    @Column(name = "respostaFinal", length = 4000)
    private String respostaFinal;

    @Column(name = "respondidoEm")
    private LocalDateTime respondidoEm;

    @Column(name = "encerradoEm")
    private LocalDateTime encerradoEm;

    @CreationTimestamp
    @Column(name = "criadoEm", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizadoEm", nullable = false)
    private LocalDateTime atualizadoEm;
}
