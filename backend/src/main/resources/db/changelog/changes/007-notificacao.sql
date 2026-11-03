--liquibase formatted sql

--changeset uniaura:011-notificacao splitStatements:true endDelimiter:;
create table notificacao (criadoEm datetime2(6) not null, createdDate datetime2, id bigint identity not null, lastModifiedDate datetime2, lidaEm datetime2(6), uid bigint, usuarioId bigint not null, tipo varchar(20) not null, link varchar(200), titulo varchar(150) not null, createdBy varchar(255), lastModifiedBy varchar(255), texto varchar(500) not null, primary key (id));
alter table notificacao add constraint fkNotificacaoUsuario foreign key (usuarioId) references usuario;
create nonclustered index ixNotificacaoUsuario on notificacao (usuarioId, criadoEm);
create unique nonclustered index uxNotificacaoUid on notificacao (uid) where uid is not null;
