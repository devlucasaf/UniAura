--liquibase formatted sql

--changeset uniaura:013-pedido-recuperacao-senha splitStatements:true endDelimiter:;
--comment Pedidos de recuperacao de senha, antes guardados em memoria (ConcurrentHashMap): agora sobrevivem a reinicio, valem em cluster e expiram. Guarda so o HASH do codigo.
create table PedidoRecuperacaoSenha (tentativas int not null, consumidoEm datetimeoffset(6), expiraEm datetimeoffset(6) not null, solicitadoEm datetimeoffset(6) not null, createdDate datetime2, id bigint identity not null, lastModifiedDate datetime2, uid bigint, usuario_id bigint not null, codigoHash varchar(100) not null, createdBy varchar(255), lastModifiedBy varchar(255), primary key (id));
alter table PedidoRecuperacaoSenha add constraint fkPedidoRecuperacaoSenhaUsuario foreign key (usuario_id) references usuario;
create nonclustered index ixPedidoRecuperacaoSenhaUsuario on PedidoRecuperacaoSenha (usuario_id, consumidoEm);
create unique nonclustered index uxPedidoRecuperacaoSenhaUid on PedidoRecuperacaoSenha (uid) where uid is not null;

--rollback drop table PedidoRecuperacaoSenha;
