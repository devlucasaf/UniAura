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

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "RefreshToken")
public class RefreshToken extends SqlServerBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, foreignKey = @ForeignKey(name = "fkRefreshTokenUsuario"))
    private Usuario usuario;

    @Column(name = "jtiHash", nullable = false, unique = true, length = 64)
    private String jtiHash;

    @Column(name = "emitidoEm", nullable = false)
    private OffsetDateTime emitidoEm;

    @Column(name = "expiraEm", nullable = false)
    private OffsetDateTime expiraEm;

    @Column(name = "revogadoEm")
    private OffsetDateTime revogadoEm;
}
