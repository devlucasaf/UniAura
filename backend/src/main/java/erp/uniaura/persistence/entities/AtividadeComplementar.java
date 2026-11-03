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
@Table(name = "atividadeComplementar")
public class AtividadeComplementar extends SqlServerBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alunoId", nullable = false, foreignKey = @ForeignKey(name = "fkAtividadeComplementarAluno"))
    private Aluno aluno;

    @Column(name = "descricao", nullable = false, length = 300)
    private String descricao;

    @Column(name = "categoria", nullable = false, length = 20)
    private CategoriaAtividadeComplementar categoria;

    @Column(name = "horas", nullable = false)
    private Integer horas;

    @Column(name = "status", nullable = false, length = 20)
    private StatusAtividadeComplementar status;

    @Column(name = "motivoRecusa", length = 500)
    private String motivoRecusa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analisadaPorId", foreignKey = @ForeignKey(name = "fkAtividadeComplementarAnalisadaPor"))
    private Usuario analisadaPor;

    @Column(name = "analisadaEm")
    private LocalDateTime analisadaEm;

    @CreationTimestamp
    @Column(name = "criadoEm", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
}
