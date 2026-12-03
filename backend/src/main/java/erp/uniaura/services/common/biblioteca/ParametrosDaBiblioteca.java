package erp.uniaura.services.common.biblioteca;

import lombok.Value;

import java.math.BigDecimal;

// --- OS PARÂMETROS DA BIBLIOTECA QUE FICAM NO CACHE: UM OBJETO IMUTÁVEL, E NÃO A ENTIDADE ---
// A entidade em cache seria compartilhada entre requisições, desligada da sessão do Hibernate: qualquer leitura de relacionamento preguiçoso
// ou alteração acidental nela afetaria todos os usuários. Aqui só há os cinco valores, que ninguém consegue mudar.
@Value
public class ParametrosDaBiblioteca {

    Integer prazoEmprestimoAluno;
    Integer prazoEmprestimoProfessor;
    Integer maximosEmprestimosSimultaneos;
    Integer maximasRenovacoes;
    BigDecimal valorMultaDia;
}
