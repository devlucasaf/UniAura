--liquibase formatted sql

--changeset uniaura:014-refresh-token splitStatements:true endDelimiter:;
--comment Refresh tokens registrados para permitir rotacao e revogacao. Guarda so o HASH do jti. on delete cascade: apagar o usuario apaga as sessoes dele.
create table RefreshToken (expiraEm datetimeoffset(6) not null, emitidoEm datetimeoffset(6) not null, revogadoEm datetimeoffset(6), createdDate datetime2, id bigint identity not null, lastModifiedDate datetime2, uid bigint, usuario_id bigint not null, jtiHash varchar(64) not null, createdBy varchar(255), lastModifiedBy varchar(255), primary key (id));
alter table RefreshToken add constraint fkRefreshTokenUsuario foreign key (usuario_id) references usuario on delete cascade;
create unique nonclustered index uxRefreshTokenJtiHash on RefreshToken (jtiHash);
create nonclustered index ixRefreshTokenUsuario on RefreshToken (usuario_id, revogadoEm);
create unique nonclustered index uxRefreshTokenUid on RefreshToken (uid) where uid is not null;

--rollback drop table RefreshToken;

--changeset uniaura:015-pedido-recuperacao-senha-cascade
--comment Sem isto, apagar um usuario que pediu recuperacao de senha falharia pela chave estrangeira (a 009 ja foi executada, por isso e um changeset novo).
alter table PedidoRecuperacaoSenha drop constraint fkPedidoRecuperacaoSenhaUsuario;
alter table PedidoRecuperacaoSenha add constraint fkPedidoRecuperacaoSenhaUsuario foreign key (usuario_id) references usuario on delete cascade;

--rollback alter table PedidoRecuperacaoSenha drop constraint fkPedidoRecuperacaoSenhaUsuario; alter table PedidoRecuperacaoSenha add constraint fkPedidoRecuperacaoSenhaUsuario foreign key (usuario_id) references usuario;
