--liquibase formatted sql

--changeset uniaura:006-mensagem-contato splitStatements:true endDelimiter:;
create table mensagemContato (createdDate datetime2, criadoEm datetime2(6) not null, id bigint identity not null, lastModifiedDate datetime2, uid bigint, assunto varchar(30) not null, telefone varchar(20), email varchar(150) not null, nome varchar(150) not null, createdBy varchar(255), lastModifiedBy varchar(255), mensagem varchar(5000) not null, primary key (id));
