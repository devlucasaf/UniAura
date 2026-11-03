--liquibase formatted sql

--changeset uniaura:005-manifestacao-publica splitStatements:true endDelimiter:;
alter table manifestacao alter column autorId bigint null;
alter table manifestacao add nomeSolicitante varchar(150);
alter table manifestacao add cpfSolicitante varchar(14);
alter table manifestacao add emailSolicitante varchar(150);
alter table manifestacao add telefoneSolicitante varchar(20);
alter table manifestacao alter column descricao varchar(max) not null;
