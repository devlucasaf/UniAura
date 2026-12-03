--liquibase formatted sql

--changeset uniaura:012-configuracao-inicial-da-biblioteca splitStatements:true endDelimiter:;
--comment Valores INICIAIS para o emprestimo funcionar num banco novo (sem esta linha, "Configuracao da biblioteca nao inicializada"). Nao sao uma politica definida: o bibliotecario ajusta tudo na tela biblioteca/configuracoes. So insere se a tabela estiver vazia.
insert into configuracaoBiblioteca (maxEmprestimosSimultaneos, maxRenovacoes, prazoEmprestimoAluno, prazoEmprestimoProfessor, valorMultaDia, atualizadoEm, uid)
select 3, 2, 7, 15, 1.00, sysdatetime(), cast(floor(rand(checksum(newid())) * 9007199254740991) as bigint) + 1
where not exists (select 1 from configuracaoBiblioteca);

--rollback delete from configuracaoBiblioteca where maxEmprestimosSimultaneos = 3 and maxRenovacoes = 2 and prazoEmprestimoAluno = 7 and prazoEmprestimoProfessor = 15 and valorMultaDia = 1.00;
