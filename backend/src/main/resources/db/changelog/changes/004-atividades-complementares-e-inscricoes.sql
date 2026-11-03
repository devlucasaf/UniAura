--liquibase formatted sql

--changeset uniaura:008-atividades-complementares-e-inscricoes splitStatements:true endDelimiter:;
create table atividadeComplementar (horas int not null, analisadaEm datetime2(6), criadoEm datetime2(6) not null, alunoId bigint not null, analisadaPorId bigint, createdDate datetime2, id bigint identity not null, lastModifiedDate datetime2, uid bigint, categoria varchar(20) not null, status varchar(20) not null, descricao varchar(300) not null, motivoRecusa varchar(500), createdBy varchar(255), lastModifiedBy varchar(255), primary key (id));
create table inscricaoEvento (criadoEm datetime2(6) not null, createdDate datetime2, eventoId bigint not null, id bigint identity not null, lastModifiedDate datetime2, uid bigint, usuarioId bigint not null, createdBy varchar(255), lastModifiedBy varchar(255), primary key (id));
alter table inscricaoEvento add constraint ukInscricaoEventoUsuario unique (eventoId, usuarioId);
alter table atividadeComplementar add constraint fkAtividadeComplementarAluno foreign key (alunoId) references aluno;
alter table atividadeComplementar add constraint fkAtividadeComplementarAnalisadaPor foreign key (analisadaPorId) references usuario;
alter table inscricaoEvento add constraint fkInscricaoEventoEvento foreign key (eventoId) references eventoAcademico;
alter table inscricaoEvento add constraint fkInscricaoEventoUsuario foreign key (usuarioId) references usuario;
create unique nonclustered index uxAtividadeComplementarUid on atividadeComplementar (uid) where uid is not null;
create unique nonclustered index uxInscricaoEventoUid on inscricaoEvento (uid) where uid is not null;
alter table eventoAcademico add vagas int;
