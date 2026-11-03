--liquibase formatted sql

--changeset uniaura:009-mensagem-contato-respondida splitStatements:true endDelimiter:;
alter table mensagemContato add respondidaEm datetime2(6);
alter table mensagemContato add respondidaPorId bigint;
alter table mensagemContato add constraint fkMensagemContatoRespondidaPor foreign key (respondidaPorId) references usuario;
create unique nonclustered index uxMensagemContatoUid on mensagemContato (uid) where uid is not null;
