--liquibase formatted sql

--changeset uniaura:017-cpf-unico-do-usuario splitStatements:true endDelimiter:;
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 select count(*) from (select cpf from usuario where cpf is not null group by cpf having count(*) > 1) repetidos
--comment Defesa em profundidade contra CPF repetido (a checagem em CriarUsuarioComponent so protege requisicoes sequenciais). Filtrado por nao nulo: usuario sem CPF continua valendo. Se esta migracao parar na precondicao, ha CPF repetido no banco: resolva os cadastros duplicados antes de subir.
create unique nonclustered index uxUsuarioCpf on usuario (cpf) where cpf is not null;

--rollback drop index uxUsuarioCpf on usuario;
