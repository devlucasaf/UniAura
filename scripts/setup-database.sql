-- --- CRIA O BANCO ---
IF DB_ID('UniAuraErpDB') IS NULL
BEGIN
    CREATE DATABASE UniAuraErpDB;
    PRINT 'Banco UniAuraErpDB criado.';
END
ELSE
    PRINT 'Banco UniAuraErpDB ja existe. Nenhuma acao.';
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'erp_academic_user')
BEGIN
    CREATE LOGIN erp_academic_user
        WITH PASSWORD = '<DEFINA_A_SENHA_ANTES_DE_EXECUTAR>',
             CHECK_POLICY       = ON,
             DEFAULT_DATABASE   = UniAuraErpDB;
    PRINT 'Login erp_academic_user criado.';
END
ELSE
    PRINT 'Login erp_academic_user ja existe. Nenhuma acao.';
GO

-- --- CRIA O USUÁRIO DO BANCO E CONCEDE ---
USE UniAuraErpDB;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'erp_academic_user')
BEGIN
    CREATE USER erp_academic_user FOR LOGIN erp_academic_user;
    PRINT 'Usuario erp_academic_user criado no banco.';
END
ELSE
    PRINT 'Usuario erp_academic_user ja existe no banco. Nenhuma acao.';
GO

-- --- CONCEDE SÓ O NECESSÁRIO: LER, GRAVAR E CRIAR/ALTERAR TABELAS (O LIQUIBASE USA ESTE USUÁRIO). NÃO É db_owner ---
ALTER ROLE db_datareader ADD MEMBER erp_academic_user;
ALTER ROLE db_datawriter ADD MEMBER erp_academic_user;
ALTER ROLE db_ddladmin ADD MEMBER erp_academic_user;
PRINT 'Permissoes de leitura, escrita e DDL concedidas a erp_academic_user (sem db_owner).';
GO

/* ------------------------------------------------------------
   OBSERVAÇÃO SOBRE AUTENTICAÇÃO SQL (MIXED MODE)
   O login SQL só funciona se a instância estiver em
   "SQL Server and Windows Authentication mode".
   Para verificar / habilitar via SSMS:
     - Clique com o botão direito na instância > Properties
       > Security > "SQL Server and Windows Authentication mode"
     - Reinicie o serviço do SQL Server.
   (A troca de modo NÃO pode ser feita 100% por T-SQL; use a UI.)
   ------------------------------------------------------------ */

