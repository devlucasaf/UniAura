--liquibase formatted sql

--changeset uniaura:016-confirmacao-de-cadastro splitStatements:true endDelimiter:;
--comment Confirmacao de e-mail da pre-matricula publica: o usuario nasce INATIVO e so ativa pelo link enviado ao e-mail pessoal. Guarda so o HASH do token.
create table ConfirmacaoDeCadastro (consumidoEm datetimeoffset(6), expiraEm datetimeoffset(6) not null, solicitadoEm datetimeoffset(6) not null, createdDate datetime2, id bigint identity not null, lastModifiedDate datetime2, uid bigint, usuario_id bigint not null, tokenHash varchar(64) not null, createdBy varchar(255), lastModifiedBy varchar(255), primary key (id));
alter table ConfirmacaoDeCadastro add constraint fkConfirmacaoDeCadastroUsuario foreign key (usuario_id) references usuario on delete cascade;
create unique nonclustered index uxConfirmacaoDeCadastroTokenHash on ConfirmacaoDeCadastro (tokenHash);
create nonclustered index ixConfirmacaoDeCadastroUsuario on ConfirmacaoDeCadastro (usuario_id, consumidoEm);
create unique nonclustered index uxConfirmacaoDeCadastroUid on ConfirmacaoDeCadastro (uid) where uid is not null;

--rollback drop table ConfirmacaoDeCadastro;
