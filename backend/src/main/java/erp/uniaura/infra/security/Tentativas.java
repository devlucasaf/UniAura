package erp.uniaura.infra.security;

import java.time.Instant;

public record Tentativas(
        int     quantidade,
        Instant expiraEm
) {}
