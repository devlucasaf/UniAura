--liquibase formatted sql

--changeset uniaura:010-registro-de-requisicao splitStatements:true endDelimiter:;
create table registroDeRequisicao (criadoEm datetime2(6) not null, createdDate datetime2, id bigint identity not null, lastModifiedDate datetime2, uid bigint, chave varchar(150) not null, createdBy varchar(255), lastModifiedBy varchar(255), primary key (id));
create nonclustered index ixRegistroDeRequisicaoChave on registroDeRequisicao (chave, criadoEm);
create unique nonclustered index uxRegistroDeRequisicaoUid on registroDeRequisicao (uid) where uid is not null;
