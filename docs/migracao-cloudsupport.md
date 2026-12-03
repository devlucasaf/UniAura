# Migração do UniAura para a arquitetura Cloudsupport

Objetivo: deixar o projeto 100% de acordo com o manual (https://cloudsupport.dev/manual/).
Princípio central: **cada funcionalidade é um `@Service` (regra de negócio) exposto por um `@Ws` (webservice)**; o frontend só consome esses endpoints.

Pontos de partida medidos (outubro/2026): 46 entidades já estendem `BaseEntity` (via `SqlServerBaseEntity`), 51 services por entidade, 48 `JpaRepository`, 120 DTOs com sufixo `DTO`, ~46 `@Ws` em estilo CRUD REST com `id`, 1 teste.

Regras de ouro durante toda a migração:
- Migrar **um módulo por vez**, em um ramo próprio, sem quebrar o frontend (manter o endpoint antigo até o frontend trocar).
- Nada de migrar e refatorar ao mesmo tempo: primeiro o comportamento é igual, depois melhora.
- Cada funcionalidade migrada só está pronta quando cumpre o "Pronto" da Fase 3 (abaixo).

---

## Fase 0 — Decisões (CONCLUÍDA)

| # | Decisão | Resultado | Quem decidiu |
|---|---------|-----------|--------------|
| D1 | Autenticação | **Manter o login próprio** (`TokenService`, JWT emitido pelo projeto). Fica como **exceção documentada** ao manual, que prevê um provedor OIDC externo. A validação do JWT continua pela cloudsupport. | Usuário |
| D2 | Estrutura | **Um único microsserviço** (`erp.uniaura`) com os pacotes do manual: `persistence.entities`, `persistence.converters`, `services` (`web`, `jobs`, `common`), `remotes`, `util`. | Padrão do manual (confirmar) |
| D3 | Banco | **Liquibase** no lugar de `ddl-auto=update` (Fase 2, item 9, feito). | Padrão do manual (confirmar) |
| D4 | URLs do frontend | **camelCase**, porque manter o hífen é um desvio do manual. Mapa de renomeação abaixo. | Usuário |
| D5 | Git | **Adotar o fluxo do manual** (Fase 9): ramos `devNN`, `--no-ff`, sem rebase/squash, tags. | Padrão do manual (confirmar) |

D2, D3 e D5 não foram escolhidas explicitamente: adotei o padrão do manual, já que a meta é 100%. Se quiser abrir mão de alguma, é só mudar a linha da tabela antes da fase correspondente.

### Consequência da D1 (login próprio)
- Fase 6, item 4: em vez de remover o `TokenService`, **documentar a exceção** no README e manter o login.
- Continua valendo o restante da Fase 6: permissões `uniaura:grupo:privilegio` na claim `roles`, auditoria por claim e `allow-paths`.
- No frontend (Fase 8), o guarda do `AppShell` com token no `localStorage` continua; o `AuthRequired`/`useAuth` da cloudsupport só entram se o login passar a ser OIDC. Registrar como exceção também.

> **Exceção à D4 (pedido do dono do projeto, outubro/2026):** as rotas do site público (`app/web`) ficam em *kebab-case* e agrupadas pelos menus: `a-universidade/{sobre,institucional}`, `cursos/{graduacao-presencial,graduacao-ead}/[tema-curso]/[curso]`, `alunos` (matrículas e termos), `noticias` e `contato`. As URLs antigas (`/web/sobre/...`, `/web/institucional/...`, `/web/matriculas`, `/web/{area}/{curso}` etc.) redirecionam por `redirects()` no `next.config.mjs`. As demais áreas (`portal-do-aluno`, `recuperar-senha`) seguem o mapa da D4.

### Mapa de renomeação da D4 (executar na Fase 8)

Pastas de rota com hífen hoje (8):

| Hoje | Passa a ser |
|------|-------------|
| `app/portal-do-aluno` | `app/portalDoAluno` |
| `app/recuperar-senha` | `app/recuperarSenha` |
| `app/portal-do-aluno/biblioteca/meus-emprestimos` | `.../biblioteca/meusEmprestimos` |
| `app/portal-do-aluno/biblioteca/minhas-reservas` | `.../biblioteca/minhasReservas` |
| `app/web/termos-processo-seletivo` | `app/web/termosProcessoSeletivo` |
| `app/web/sobre/estrutura-fisica` | `app/web/sobre/estruturaFisica` |
| `app/web/sobre/premios-e-rankings` | `app/web/sobre/premiosERankings` |
| `app/web/sobre/regimento-universitario` | `app/web/sobre/regimentoUniversitario` |

Também com hífen e fora da regra: os 4 CSS (`design-system.css`, `erp-central.css`, `portal-aluno.css`, `primereact-tema.css`), que viram `designSystem.css`, `erpCentral.css`, `portalAluno.css`, `primereactTema.css`.

Não muda: os `slugs` de curso nas URLs dinâmicas (`/web/tecnologia/ciencia-da-computacao`). São dados, não nomes de pasta.

Impacto medido (referências a atualizar): `portal-do-aluno` em 52 pontos de 24 arquivos (menus, `auth.js`, redirecionamentos, rodapé, links), `recuperar-senha` em 3 pontos de 2 arquivos, e 1 a 2 pontos para cada uma das demais. O `basePath` (`/uniaura/app`), a API (`/api`) e o `localStorage` não são afetados.

Cuidados na execução:
1. Renomear a pasta e **todas** as referências no mesmo commit, depois conferir com busca textual que não sobrou o nome antigo.
2. Em `next.config.js`, criar **redirecionamentos permanentes** das URLs antigas para as novas, para favoritos e links já divulgados não quebrarem.
3. Como o sistema de arquivos do Windows ignora maiúsculas e o Linux não, renomear com `git mv` em duas etapas (nome temporário) para o Git registrar a troca, e testar em um ambiente case-sensitive antes de publicar.
4. Rodar as rotas principais (login, home do aluno, disciplinas, cadastro, recuperar senha, site) depois da troca.

Entregável da fase: decisões registradas (feito) e mapa de impacto levantado (feito). Próximo passo: **Fase 1**.

## Fase 1 — Preparação e rede de segurança

1. Criar o ramo `dev1` a partir do `main` e configurar o Git: `push.followTags=true`, `pull.rebase=false`, `core.autocrlf=false`.
2. Escrever **testes de contrato** dos endpoints atuais (login, `/alunos/me`, pré-matrícula, recuperação de senha) antes de mexer. Hoje há 1 teste.
3. Listar todos os endpoints atuais (Swagger `/api/v3/api-docs`) e o que o frontend chama (`api(` aparece 60 vezes). Esse inventário vira a lista de funcionalidades da Fase 3.
4. Configurar propriedades que o manual descreve: `cloudsupport.ws.path-prefix`, `cloudsupport.error.tracking-generator`, `cloudsupport.auditing.auditor-jwt-claim`, `cloudsupport.jobs.repository=jdbc`.
5. Conferir o `/actuator/health` (hoje devolve 503) e as probes `/livez` e `/readyz`.

## Fase 2 — Persistência (`persistence.entities` e `persistence.converters`) — EM ANDAMENTO

Status por item (ramo `dev1`; o backend compila, falta subir e rodar contra o banco):

- [x] 1. **Pacotes:** 87 arquivos (46 entidades e 41 enums) movidos para `erp.uniaura.persistence.entities`, sem subpacotes. O enum `Turno` existia duplicado (aluno e turma, idêntico) e foi unificado. 210 arquivos tiveram o import atualizado. Os 8 literais de enum em JPQL (`MultaRepository`, `PainelCoordenacaoRepository`) viraram parâmetros SpEL (`:#{T(...).ATIVA}`), para passarem pelo conversor.
- [x] 2. **uid:** campo `uid` (`Long`, 54 bits) em `SqlServerBaseEntity`, gerado no `@PrePersist` por `UidGenerator.nextLong()`, herdado pelas 46 entidades. **Falta rodar `docs/sql/fase2UidIndices.sql`** (preenche as linhas antigas e cria o índice único filtrado), depois de subir o backend uma vez.
- [ ] 3. **`OffsetDateTime`:** adiado de propósito. O tipo do campo na entidade, os DTOs e o JSON que o frontend lê mudam juntos; faz sentido trocar **junto com cada funcionalidade na Fase 3**, quando o DTO também vira `Params`/`Retorno`.
- [x] 4. **`List` → `Set`:** nada a fazer, as entidades já não têm coleções.
- [x] 5. **`@OneToOne`:** 7 trocados por `@ManyToOne(fetch = LAZY, optional = false)` (Aluno, Professor, Funcionario, Responsavel, Pagamento, Multa, PlanoEnsino), mantendo `unique = true` no `JoinColumn` e um comentário com a cardinalidade. `@ManyToMany` não existia.
- [x] 6. **`cascade` e `LAZY`:** nada a fazer, nenhuma entidade usa `cascade` e todas as associações já são `LAZY`.
- [x] 7. **`equals`/`hashCode`/`Comparable`/regras nas entidades:** nada a fazer (verificado).
- [x] 8. **Enums:** os 41 enums ganharam `getId()` e `getEnum(String)`, e cada um tem um `@Converter(autoApply = true)` em `persistence.converters`. O valor gravado continua sendo o **nome da constante** (o mesmo texto do `@Enumerated(STRING)` anterior), então **os dados do banco não mudam**. Os `@Enumerated` das entidades foram removidos.
- [x] 9. **Liquibase:** feito. `liquibase-core` entrou no `pom.xml`; o changelog está em `backend/src/main/resources/db/changelog` (`db.changelog-master.xml` inclui `changes/001-esquema-inicial.sql`, em SQL formatado do Liquibase). O SQL foi gerado pelo próprio Hibernate a partir das 48 entidades (dialeto SQL Server, sem acessar o banco) e tem 4 changesets: tabelas, chaves únicas, chaves estrangeiras e índices únicos filtrados de `uid` (um por tabela, `ux<Tabela>Uid`). `ddl-auto` passou de `update` para `validate`, então o Hibernate só confere o mapeamento. `docs/sql/acompanhamento-uid.sql` foi apagado (o item 004 do changelog o substitui). Como o banco pôde ser recriado, não há changelog de baseline: apague o `UniAuraErpDB` e crie vazio; o Liquibase monta tudo na primeira subida. Mudanças futuras entram como `002-...sql`, `003-...sql`, nunca editando um arquivo já executado.

Antes de dar a fase por concluída:
1. [x] Subir o backend e conferir que não há erro de mapeamento: **verificado em 13/10/2026** (Hibernate inicializou, 48 repositórios, 38 `@Ws` e 3 `@Job`). Falta exercitar as consultas com SpEL do `PainelCoordenacaoRepository` em tempo de execução.
2. ~~Rodar `docs/sql/fase2UidIndices.sql`~~ — os índices de `uid` agora nascem no changelog do Liquibase.
3. Testar login, `/alunos/me`, pré-matrícula e o painel da coordenação.
## Fase 3 — Camada de negócio (`services`) — receita por funcionalidade

Transformar cada **entidade-service** em **várias funcionalidades**. Exemplo: `AlunoService` vira `CadastrarAluno`, `AlterarAluno`, `PesquisarAlunos`, `DetalharAluno`, `InativarAluno`.

Receita (repetir para cada funcionalidade):
1. Criar o pacote `services.web.<assunto>.<nomeFuncionalidade>.v1` (um subpacote por versão).
2. Criar `<Funcionalidade>ServiceV1 extends BaseService`, `@Service`, com **um** método público e `@Transactional` (`readOnly = true` nas consultas). Sem `throws` nas assinaturas.
3. Criar os DTOs `<Funcionalidade>ParamsV1` (entrada) e `<Funcionalidade>RetornoV1` (saída), sem sufixo `DTO`. O service nunca devolve entidade.
4. Trocar o uso de `JpaRepository` por `findById`, `findByUid`, `findByAttr`, `findAll`, `cb()`/`em()` e Active Record (`persist()`, `merge()`, `remove()`). Paginação passa a ser parâmetro/retorno próprio (sem `Page`/`Pageable` do Spring Data).
5. Lançar erros de negócio com `cloudsupport.services.BusinessException`.
6. Quebrar métodos longos em `@Fragment` (`<Funcionalidade>XxxFragment`, mesmo pacote); lógica usada por duas ou mais funcionalidades vai para `@Component` em `services.common.<assunto>`.
7. Escrever teste da funcionalidade.

Pronto da funcionalidade: um service, uma classe `Ws`, DTOs no padrão, sem repositório Spring Data, sem entidade na API, com teste.

### Progresso da Fase 3

| Funcionalidade | Pacote | Estado |
|---|---|---|
| `PesquisarDisciplinasDoAluno` (piloto, **nova**) | `erp.uniaura.services.web.academico.pesquisarDisciplinasDoAluno.v1` | Feita: `ServiceV1` + `WsV1` + `RetornoV1` + `CatalogoFragmentV1`. Endpoint `GET /api/uniaura/pesquisarDisciplinasDoAluno.v1`. O catálogo vem de `resources/catalogo/cursos.json` (fonte única, no backend). O frontend a consome por `app/remotes/uniaura/academico/pesquisarDisciplinasDoAlunoRemote.js`. Falta testar rodando o backend. |

| `PesquisarCursos`, `DetalharCurso`, `CadastrarCurso`, `AlterarCurso`, `RemoverCurso` | `erp.uniaura.services.web.curso.<funcionalidade>.v1` | Feitas (substituem o antigo `/cursos`: CRUD, `CursoService`, `CursoRepository` e DTOs foram **apagados**). API só com GET/POST e `uid`. Paginação por `de`/`qtd`/`ordem` (`PageableQuery` da cloudsupport). Falta testar rodando. |
| `PesquisarDisciplinasDoCurso` | `erp.uniaura.services.web.disciplina.pesquisarDisciplinasDoCurso.v1` | Feita (substitui `GET /cursos/{id}/disciplinas`). |
| `BuscarCursoComponent` (`@Component`) | `erp.uniaura.services.common.curso` | Busca `Curso` por `uid` (funcionalidades novas) ou por `id` (uso **transitório** de DisciplinaService, TurmaService, ColegiadoService e PainelCoordenacaoService). |

| `PesquisarDisciplinas`, `DetalharDisciplina`, `CadastrarDisciplina`, `AlterarDisciplina`, `RemoverDisciplina` | `erp.uniaura.services.web.disciplina.<funcionalidade>.v1` | Feitas (substituem o antigo `/disciplinas`: `DisciplinaService`, repositórios, DTOs e controlador **apagados**). `buscarPorCodigo` virou o filtro `codigo` de `PesquisarDisciplinas`. Falta testar rodando. |
| `PesquisarPrerequisitosDaDisciplina`, `AdicionarPrerequisitoDaDisciplina`, `RemoverPrerequisitoDaDisciplina` | `erp.uniaura.services.web.disciplina.<funcionalidade>.v1` | Feitas (substituem `/disciplinas/{id}/prerequisitos`). |
| `BuscarDisciplinaComponent` (`@Component`) | `erp.uniaura.services.common.disciplina` | Busca `Disciplina` por `uid` ou, transitoriamente, por `id` (TurmaService). |
| `PesquisarTurmas`, `DetalharTurma`, `CadastrarTurma`, `AlterarTurma`, `RemoverTurma` | `erp.uniaura.services.web.turma.<funcionalidade>.v1` | Feitas (substituem o antigo `/turmas`: `TurmaService`, repositórios, DTOs e controlador **apagados**). `buscarPorCodigo` virou o filtro `codigo` de `PesquisarTurmas`. Falta testar rodando. |
| `PesquisarAlunosDaTurma`, `PesquisarDisciplinasDaTurma`, `AdicionarDisciplinaNaTurma`, `RemoverDisciplinaDaTurma` | `erp.uniaura.services.web.turma.<funcionalidade>.v1` | Feitas (substituem `/turmas/{id}/alunos` e `/turmas/{id}/disciplinas`). |
| `BuscarTurmaComponent`, `BuscarTurmaDisciplinaComponent`, `BuscarProfessorComponent` | `erp.uniaura.services.common.<turma|professor>` | Busca por `uid`/`id`. Os de turma e vínculo servem a Matrícula, Coordenação, Atividade, Avaliação, Frequência, Material e Nota (que ainda usam `id`); o de professor, a Turma (Professor ainda não migrou). `BuscarDisciplinaComponent.buscarPorId` foi removido (ninguém mais usa). |

Observação: `TurmaDisciplinaResponseDTO` foi movido para `modules/coordenacao/dto`, único módulo antigo que ainda o devolve (`AlocacaoDocenteService`).
| `PesquisarProfessores`, `DetalharProfessor`, `CadastrarProfessor`, `AlterarProfessor`, `RemoverProfessor` | `erp.uniaura.services.web.professor.<funcionalidade>.v1` | Feitas (substituem o antigo `/professores`: `ProfessorService`, repositórios, DTOs e controlador **apagados**). O retorno agora é plano (nome, e-mail etc. do usuário no mesmo nível). Falta testar rodando. |
| `PesquisarDisciplinasDoProfessor`, `AdicionarDisciplinaAoProfessor`, `RemoverDisciplinaDoProfessor` | `erp.uniaura.services.web.professor.<funcionalidade>.v1` | Feitas (substituem `/professores/{id}/disciplinas`). Usam `disciplinaUid`; internamente o vínculo guarda o `id` da disciplina (coluna `disciplinaId`). |
| `BuscarProfessorComponent` (+ `buscarPorUid` e `buscarPorUsuarioId`), `VerificarProfessorHabilitadoComponent` | `erp.uniaura.services.common.professor` | Servem a Turma (novas funcionalidades) e aos módulos antigos de Avaliação, Coordenação, Estágio, Frequência e TCC. |

Pendência de Professor: `CadastrarProfessor` ainda chama o `UsuarioService` antigo para criar o usuário (transitório, sai quando Usuário migrar).
| `PesquisarEventosAcademicos`, `PesquisarEventosPublicos`, `DetalharEventoAcademico`, `CadastrarEventoAcademico`, `AlterarEventoAcademico`, `RemoverEventoAcademico` | `erp.uniaura.services.web.calendario.<funcionalidade>.v1` | Feitas (substituem o antigo `/eventos-academicos`; módulo **apagado**). `PesquisarEventosPublicos` é público: `/uniaura/pesquisarEventosPublicos.v1` entrou em `cloudsupport.security.allow-paths` no lugar de `/eventos-academicos/publicos`. Componente: `BuscarEventoAcademicoComponent`. Falta testar rodando. |
| `PesquisarComunicados`, `PesquisarMural`, `CadastrarComunicado`, `AlterarComunicado`, `RemoverComunicado` | `erp.uniaura.services.web.comunicado.<funcionalidade>.v1` | Feitas (substituem o antigo `/comunicados` e `/comunicados/mural`; módulo **apagado**). A turma agora é `turmaUid` (o comunicado guarda o `id` por dentro). Falta testar rodando. |
| `BuscarComunicadoComponent`, `VerificarAutorizacaoDoComunicadoComponent`, `BuscarUsuarioComponent`, `ConsultarUidDasTurmasComponent` | `erp.uniaura.services.common.<comunicado|usuario|turma>` | `BuscarUsuarioComponent` (por `id` do token) já serve de base para a migração de Usuário. |
| `DetalharMaterial`, `PesquisarMateriaisDaTurmaDisciplina`, `CadastrarMaterial`, `AlterarMaterial`, `RemoverMaterial` | `erp.uniaura.services.web.material.<funcionalidade>.v1` | Feitas (substituem o antigo `/materiais`; módulo **apagado**). Cadastrar e alterar continuam em multipart (parte `dados` em JSON + parte `arquivo`). O vínculo é `turmaDisciplinaUid` (o `uid` devolvido por `PesquisarDisciplinasDaTurma`). Falta testar o upload rodando. |
| `BuscarMaterialComponent`, `VerificarAutorizacaoDoMaterialComponent`, `AplicarArquivoOuLinkDoMaterialComponent` | `erp.uniaura.services.common.material` | O último concentra a regra de arquivo/link e usa o `StorageService`. |
| `PesquisarFuncionarios`, `DetalharFuncionario`, `CadastrarFuncionario`, `AlterarFuncionario`, `RemoverFuncionario` | `erp.uniaura.services.web.funcionario.<funcionalidade>.v1` | Feitas (substituem o antigo `/funcionarios`; módulo **apagado**). Retorno plano (dados do usuário no mesmo nível). `CadastrarFuncionario` ainda chama o `UsuarioService` antigo (transitório). Componente: `BuscarFuncionarioComponent`. Falta testar rodando. |
| `PesquisarResponsaveis`, `DetalharResponsavel`, `CadastrarResponsavel`, `AlterarResponsavel`, `RemoverResponsavel`, `PesquisarAlunosDoResponsavel`, `VincularAlunoAoResponsavel`, `DesvincularAlunoDoResponsavel` | `erp.uniaura.services.web.responsavel.<funcionalidade>.v1` | Feitas (substituem o antigo `/responsaveis`). Identificam por `uid`. `CadastrarResponsavel` ainda chama o `UsuarioService` antigo (transitório, sai quando Usuário migrar). |
| `BuscarResponsavelComponent`, `BuscarVinculoComponent`, `BuscarAlunoComponent` (só `buscarPorUid`) | `erp.uniaura.services.common.<responsavel|aluno>` | `BuscarAlunoComponent` cresce quando Aluno migrar. |
| **NOVO** `CadastrarAcompanhamentoEspecial`, `PesquisarAcompanhamentosEspeciais`, `DetalharAcompanhamentoEspecial`, `AlterarAcompanhamentoEspecial`, `RegistrarAtendimentoDeAcompanhamento`, `PesquisarRegistrosDeAcompanhamento` | `erp.uniaura.services.web.acompanhamento.<funcionalidade>.v1` | Módulo criado já no padrão Cloudsupport (alunos especiais acompanhados pelo departamento de acolhimento). Entidades `AcompanhamentoEspecial` e `RegistroDeAcompanhamento`; enums `TipoNecessidadeEspecial`, `StatusAcompanhamento`, `TipoRegistroAcompanhamento` (com conversores). Acesso só ADMIN e COORDENADOR (dado sensível, LGPD) até existir um cargo próprio do departamento. Rodar `docs/sql/acompanhamento-uid.sql` depois da primeira subida. |
| `BuscarAcompanhamentoEspecialComponent` | `erp.uniaura.services.common.acompanhamento` | Reaproveitado por 4 funcionalidades. |

| `RegistrarManifestacao`, `PesquisarMinhasManifestacoes`, `PesquisarManifestacoes`, `DetalharManifestacao`, `ResponderManifestacao` | `erp.uniaura.services.web.ouvidoria.<funcionalidade>.v1` | Feitas (substituem o antigo `/ouvidoria/manifestacoes`). `DetalharManifestacao` aceita `uid` ou `protocolo`. Sem consumidor no frontend. |
| `BuscarManifestacaoComponent` | `erp.uniaura.services.common.ouvidoria` | `buscarPorUid` e `buscarPorProtocolo`. |

| `EmitirDeclaracaoDeMatricula`, `EmitirHistoricoEscolar`, `EmitirCertificadoDeConclusao`, `PesquisarCertificadosEmitidos`, `VerificarCertificado` | `erp.uniaura.services.web.certificado.<funcionalidade>.v1` | Feitas (substituem o antigo `/certificados`). As 3 emissões respondem o PDF como anexo (`ResponseEntity<byte[]>`); **confirmar com o responsável pela arquitetura se o manual aceita resposta binária num `@Ws`** (o manual só restringe a entrada a GET/POST). O aluno passou a só emitir o próprio documento (antes qualquer `ROLE_ALUNO` emitia de qualquer aluno). `VerificarCertificado` é público: `/certificados/verificar` saiu do `allow-paths` e entrou `/uniaura/verificarCertificado.v1`. `EmitirHistoricoEscolar` lê as notas pelo `ListarNotasDoAlunoComponent` (a pendência de Nota foi resolvida). |
| `BuscarAlunoParaEmissaoComponent`, `RegistrarEmissaoDeCertificadoComponent`, `MontarPdfDeCertificadoComponent` | `erp.uniaura.services.common.certificado` | Reaproveitados pelas 3 emissões. |

| `AbrirProcesso`, `PesquisarMeusProcessos`, `PesquisarProcessos`, `DetalharProcesso`, `TramitarProcesso`, `CancelarProcesso` | `erp.uniaura.services.web.processo.<funcionalidade>.v1` | Feitas (substituem o antigo `/processos`). `DetalharProcesso` aceita `uid` ou `protocolo`. Sem consumidor no frontend. O `PainelCoordenacao` antigo continua lendo a entidade `Processo` por JPQL. |
| `BuscarProcessoComponent`, `RegistrarMovimentacaoDoProcessoComponent`, `ValidarTransicaoDoProcessoComponent` | `erp.uniaura.services.common.processo` | Reaproveitados por Abrir, Tramitar e Cancelar. `BuscarAlunoComponent` ganhou `buscarPorUsuarioId`. |

| `EnviarDocumentoDoAluno`, `PesquisarMeusDocumentos`, `PesquisarDocumentosDoAluno`, `AnalisarDocumento`, `RemoverDocumento` | `erp.uniaura.services.web.documento.<funcionalidade>.v1` | Feitas (substituem o antigo `/documentos`). O histórico de versões virou o filtro `tipo` + ordem `-versao` de `PesquisarDocumentosDoAluno`. `EnviarDocumentoDoAluno` é multipart (`dados` + `arquivo`). Sem consumidor no frontend. |
| `BuscarDocumentoDoAlunoComponent` | `erp.uniaura.services.common.documento` | Reaproveitado por Analisar e Remover. |

Pendência de Documento: o `LgpdService` antigo chama `PesquisarMeusDocumentosServiceV1` e o `DadosPessoaisResponseDTO` carrega `PesquisarMeusDocumentosDocumentoRetornoV1` (transitório, sai quando o LGPD migrar).

| `CadastrarAtividade`, `AlterarAtividade`, `RemoverAtividade`, `DetalharAtividade`, `PesquisarAtividadesDaTurmaDisciplina` | `erp.uniaura.services.web.atividade.<funcionalidade>.v1` | Feitas (substituem o antigo `/atividades`). Identificam o vínculo turma/disciplina por `turmaDisciplinaUid`. Sem consumidor no frontend. |
| `EntregarAtividade`, `AvaliarEntrega`, `PesquisarEntregasDaAtividade`, `PesquisarEntregasDoAluno` | `erp.uniaura.services.web.atividade.<funcionalidade>.v1` | Feitas. `EntregarAtividade` é multipart (`dados` + `arquivo`). Endurecimentos: o professor só lista as entregas das próprias atividades; o aluno só lê as próprias entregas e o responsável só as dos alunos vinculados (antes qualquer `ROLE_ALUNO`/`ROLE_RESPONSAVEL` lia de qualquer aluno). A checagem de matrícula ATIVA virou JPQL em `Matricula` (o `MatriculaRepository` antigo não é mais usado por Atividade). |
| `BuscarAtividadeComponent`, `VerificarAutorizacaoDaAtividadeComponent`, `VerificarProfessorDaDisciplinaComponent` | `erp.uniaura.services.common.<atividade|professor>` | O último saiu do componente de Material (agora compartilhado por Material e Atividade). `BuscarResponsavelComponent` ganhou `buscarPorUsuarioId`. |

| `RegistrarAvaliacaoDocente`, `ConsultarMediaDaTurmaDisciplina`, `ConsultarMediaDoProfessor`, `ConsultarMeuDesempenho`, `PesquisarComentariosDaTurmaDisciplina` | `erp.uniaura.services.web.avaliacaoDocente.<funcionalidade>.v1` | Feitas (substituem o antigo `/avaliacoes-docente`). Comentários continuam anônimos e agora são paginados. Sem consumidor no frontend. |
| `ResumirAvaliacoesDocenteComponent` (+ `ResumoDeAvaliacaoDocente`, um `record`) | `erp.uniaura.services.common.avaliacaoDocente` | Reaproveitado pelas 3 consultas de média. |

| `CadastrarAula`, `PesquisarFrequenciasDaAula`, `RegistrarChamada`, `ConsultarPercentualDePresenca`, `ConsultarResumoDeFrequenciaDoAluno` | `erp.uniaura.services.web.frequencia.<funcionalidade>.v1` | Feitas (substituem o antigo `/aulas` e `/alunos/{id}/frequencia`). `CadastrarAula` e `RegistrarChamada` agora exigem ser o professor da disciplina (ou coordenação/admin); antes qualquer professor mexia em qualquer turma. A chamada identifica o aluno por `alunoUid`; a disciplina, por `disciplinaUid`. Sem consumidor no frontend. |
| `BuscarAulaComponent`, `CalcularPercentualDePresencaComponent` (+ `PercentualDePresenca`, um `record`) | `erp.uniaura.services.common.frequencia` | O cálculo é reaproveitado pelas duas consultas de percentual. |

| `LancarNota`, `AlterarNota`, `RemoverNota`, `PesquisarNotasDaTurmaDisciplina`, `PesquisarNotasDoAluno`, `ConsultarBoletim` | `erp.uniaura.services.web.nota.<funcionalidade>.v1` | Feitas (substituem o antigo `/notas`, `/turmas/{id}/disciplinas/{id}/notas` e `/alunos/{id}/boletim`). Identificam por `uid`; o boletim recebe `periodoLetivo`. O e-mail de aviso ao aluno continua no `LancarNota`. Sem consumidor no frontend. |
| `BuscarNotaComponent`, `VerificarPermissaoDeLancamentoDeNotaComponent`, `ListarNotasDoAlunoComponent` | `erp.uniaura.services.common.nota` | O último serve ao histórico escolar do Certificado. |

Pendência de Nota: o `LgpdService` antigo chama `PesquisarNotasDoAlunoServiceV1` e o `DadosPessoaisResponseDTO` carrega `PesquisarNotasDoAlunoNotaRetornoV1` (transitório, sai quando o LGPD migrar).

| `MatricularAluno`, `TrancarMatricula`, `CancelarMatricula`, `DetalharMatricula`, `PesquisarMatriculas` | `erp.uniaura.services.web.matricula.<funcionalidade>.v1` | Feitas (substituem o antigo `/matriculas`). O histórico do aluno virou o filtro `alunoUid` de `PesquisarMatriculas`. Identificam aluno, turma e matrícula por `uid`. Sem consumidor no frontend. A turma atual do aluno continua guardada por `id` em `Aluno.turmaAtualId` (sai quando Aluno migrar). |
| `BuscarMatriculaComponent`, `AlterarStatusDaMatriculaComponent` | `erp.uniaura.services.common.matricula` | O segundo é reaproveitado por Trancar e Cancelar. |

| `AbrirEstagio`, `PesquisarEstagios`, `DetalharEstagio`, `ConsultarMeuEstagio`, `EncerrarEstagio` | `erp.uniaura.services.web.estagio.<funcionalidade>.v1` | Feitas (substituem o antigo `/estagios`). Aluno e professor orientador por `uid`. Endurecimentos: `AbrirEstagio` recusa fim previsto anterior ao início; `EncerrarEstagio` recusa o status `EM_ANDAMENTO`. |
| `EnviarRelatorioDeEstagio`, `PesquisarRelatoriosDoEstagio`, `AnalisarRelatorioDeEstagio` | `erp.uniaura.services.web.estagio.<funcionalidade>.v1` | Feitas (substituem `/estagios/{id}/relatorios`). `EnviarRelatorioDeEstagio` é multipart (`dados` + `comprovante` opcional). Endurecimentos: listar relatórios passou a exigir ser o aluno dono ou equipe acadêmica (antes qualquer autenticado lia); analisar recusa o resultado `PENDENTE`. Sem consumidor no frontend. |
| `BuscarEstagioComponent`, `VerificarAcessoAoEstagioComponent` | `erp.uniaura.services.common.estagio` | O segundo é reaproveitado por enviar e listar relatórios. |

| `AbrirTcc`, `PesquisarTccs`, `DetalharTcc`, `ConsultarMeuTcc`, `AgendarDefesaDoTcc`, `FinalizarTcc` | `erp.uniaura.services.web.tcc.<funcionalidade>.v1` | Feitas (substituem o antigo `/tccs`). Aluno e professores por `uid`. Os filtros de `PesquisarTccs` (aluno, orientador, status) agora se combinam (antes só valia o primeiro informado). |
| `EnviarEntregaDeTcc`, `PesquisarEntregasDoTcc`, `AnalisarEntregaDeTcc` | `erp.uniaura.services.web.tcc.<funcionalidade>.v1` | Feitas (substituem `/tccs/{id}/entregas`). `EnviarEntregaDeTcc` é multipart (`dados` + `arquivo`). Endurecimentos: listar entregas exige ser o aluno dono, professor, coordenação ou admin (antes qualquer autenticado lia); analisar exige que o professor seja orientador ou coorientador do TCC e recusa o resultado `PENDENTE`. |
| `ConvocarMembroDaBanca`, `PesquisarMembrosDaBanca`, `LancarNotaDaBanca` | `erp.uniaura.services.web.tcc.<funcionalidade>.v1` | Feitas (substituem `/tccs/{id}/banca`). Endurecimento: o professor só lança a própria nota (antes qualquer professor lançava a de qualquer membro); coordenação e admin continuam lançando a de qualquer um. `PesquisarMembrosDaBanca` ordena por `id` (ordem de convocação). Sem consumidor no frontend. |
| `BuscarTccComponent`, `VerificarAcessoAoTccComponent` | `erp.uniaura.services.common.tcc` | O segundo é reaproveitado por enviar e listar entregas. |

| Biblioteca — Livro: `PesquisarLivros`, `DetalharLivro`, `CadastrarLivro`, `AlterarLivro`, `RemoverLivro`; Exemplar: `PesquisarExemplaresDoLivro`, `DetalharExemplar` (uid ou código de barras), `GerarCodigoDeBarras`, `CadastrarExemplar`, `AlterarExemplar`, `RemoverExemplar` | `erp.uniaura.services.web.biblioteca.<funcionalidade>.v1` | Feitas (substituem `/biblioteca/livros` e `/biblioteca/exemplares`). `CadastrarLivro`/`AlterarLivro` são multipart (`dados` + `capa`). |
| Biblioteca — Empréstimo: `RegistrarEmprestimo`, `DevolverEmprestimo`, `RenovarEmprestimo`, `DetalharEmprestimo`, `PesquisarEmprestimosDoUsuario` (equipe), `PesquisarMeusEmprestimos`; Multa: `PesquisarMultas`, `PesquisarMinhasMultasPendentes`, `PagarMulta`, `CancelarMulta`; Reserva: `ReservarLivro`, `CancelarReserva`, `PesquisarFilaDeReservasDoLivro`, `PesquisarMinhasReservas`; Configuração: `ConsultarConfiguracaoDaBiblioteca`, `AlterarConfiguracaoDaBiblioteca` | `erp.uniaura.services.web.biblioteca.<funcionalidade>.v1` | Feitas (substituem `/biblioteca/emprestimos`, `/multas`, `/reservas` e `/configuracoes`). A equipe identifica o usuário por `usuarioUid` (a tela pede o UID); o usuário logado usa os endpoints "Meus/Minhas", sem id. `RegistrarEmprestimo` aceita `codigoBarras` direto (a tela deixou de buscar o exemplar antes). `DevolverEmprestimo`/`RenovarEmprestimo` não devolvem o detalhe; a tela chama `DetalharEmprestimo`. **Endurecimentos:** empréstimos, reservas e multas de outro usuário deixaram de ser legíveis por qualquer autenticado; renovar e detalhar empréstimo exigem ser o dono ou a equipe da biblioteca (BIBLIOTECARIO/ADMIN); cancelar reserva idem. O `MultaGeradaEvent` foi removido (ninguém o escutava). |
| `BuscarLivroComponent`, `BuscarExemplarComponent`, `BuscarEmprestimoComponent`, `BuscarReservaComponent`, `BuscarMultaComponent`, `ObterConfiguracaoDaBibliotecaComponent` (com cache), `CalcularDiasDeAtrasoComponent`, `CalcularPrazoDoEmprestimoComponent`, `ReordenarFilaDeReservasComponent`, `VerificarAcessoAoEmprestimoComponent`, `VerificarMultaPendenteDoUsuarioComponent`, `BuscarValorDaMultaDoEmprestimoComponent`, `ContarExemplaresDoLivroComponent`, `GerarCodigoDeBarrasComponent`, `MarcarEmprestimosVencidosComponent`, `ExpirarReservasNaoRetiradasComponent` | `erp.uniaura.services.common.biblioteca` | `BuscarUsuarioComponent` ganhou `buscarPorUid`. |
| Jobs da Biblioteca: `MarcarEmprestimosVencidos` (3h), `ExpirarReservasNaoRetiradas` (3h30) | `erp.uniaura.services.jobs.<nome>` | Movidos de `modules/biblioteca/scheduler`; a regra vive nos componentes acima. A troca para repositório JDBC da Fase 5 continua pendente. |
| Financeiro — `PesquisarMensalidades`, `PesquisarMinhasMensalidades`, `DetalharMensalidade`, `CadastrarMensalidade`, `AlterarMensalidade`, `RemoverMensalidade`, `RegistrarPagamentoDaMensalidade`, `GerarPixDaMensalidade`, `GerarBoletoDaMensalidade` | `erp.uniaura.services.web.financeiro.<funcionalidade>.v1` | Feitas (substituem `/mensalidades`; o frontend não consumia). Pagamento fica dentro do retorno da mensalidade (campos `formaPagamento`, `valorPago`, `valorMulta`, `dataPagamento`). |
| Job do Financeiro: `MarcarMensalidadesAtrasadas` (4h) | `erp.uniaura.services.jobs.marcarMensalidadesAtrasadas` | Regra no `MarcarMensalidadesAtrasadasComponent`; envia e-mail ao aluno. |

| Coordenação — Painel: `ConsultarPainelDaCoordenacao`; Alocação: `AlocarProfessorNaTurmaDisciplina`, `DefinirProfessorRegenteDaTurma`, `ConsultarCargaHorariaDoProfessor`; Plano de ensino: `CadastrarPlanoDeEnsino`, `AlterarPlanoDeEnsino`, `SubmeterPlanoDeEnsino`, `AvaliarPlanoDeEnsino`, `PesquisarPlanosDeEnsino`, `PesquisarMeusPlanosDeEnsino`, `DetalharPlanoDeEnsino` (por `uid` ou `turmaDisciplinaUid`); Colegiado: `AgendarReuniaoDoColegiado`, `AlterarReuniaoDoColegiado`, `ConvocarParticipanteDaReuniao`, `RemoverParticipanteDaReuniao`, `RegistrarAtaDaReuniao`, `CancelarReuniaoDoColegiado`, `PesquisarReunioesDoColegiado`, `DetalharReuniaoDoColegiado` | `erp.uniaura.services.web.coordenacao.<funcionalidade>.v1` | Feitas. Antes só o painel (`/painel-coordenacao`) tinha endpoint; alocação, plano e colegiado eram serviços sem controlador, e agora ganham endpoints (`ROLE_COORDENADOR`/`ROLE_ADMIN`; o professor cadastra, altera, submete e detalha o próprio plano). O frontend não consumia nenhum deles. |

| Auditoria — `PesquisarLogsDeAuditoria` (ADMIN); componente `RegistrarAuditoriaComponent` | `erp.uniaura.services.web.auditoria.pesquisarLogsDeAuditoria.v1`, `services/common/auditoria` | Feitas. O componente substitui o `AuditoriaService` antigo em Aluno, LGPD, Pré-matrícula e Financeiro (continua best effort). Filtro por entidade tem prioridade sobre usuário; usuário vira `usuarioUid`. |
| Relatório — `GerarRelatorioFinanceiro`, `GerarRelatorioDaBiblioteca` | `erp.uniaura.services.web.relatorio.<funcionalidade>.v1` | Feitas (substituem `/relatorios/financeiro` e `/relatorios/biblioteca`); consultas JPQL direto no serviço, sem repositórios. O frontend não consumia. |

| Usuário — `PesquisarUsuarios`, `DetalharUsuario`, `CadastrarUsuario`, `AlterarUsuario`, `RemoverUsuario`; componentes `CriarUsuarioComponent`, `ConsultarUsuarioComponent` | `erp.uniaura.services.web.usuario.<funcionalidade>.v1` | Feitas. `CadastrarUsuario` também substitui o antigo `/auth/register`. Os cadastros de Aluno, Professor, Funcionário, Responsável, Pré-matrícula e o `AdminSeeder` criam o usuário pelo `CriarUsuarioComponent`. `UsuarioAutenticadoProvider` e `UsuarioDetailsService` (infra do login) usam o `ConsultarUsuarioComponent`. |
| Autenticação — `AutenticarUsuario`, `RenovarToken`, `AlterarMinhaSenha`, `ConsultarUsuarioLogado`, `SolicitarRecuperacaoDeSenha`, `RedefinirSenha` | `erp.uniaura.services.web.autenticacao.<funcionalidade>.v1` | Feitas, mantendo a exceção D1 (login e JWT próprios; `TokenService`, `LoginRateLimiter` e `SecurityConfig` ficam). Públicas por `allow-paths`: `autenticarUsuario`, `renovarToken`, `solicitarRecuperacaoDeSenha`, `redefinirSenha` e `realizarPreMatricula`. O login devolve `usuario` (com `uid`) no lugar de `usuarioDTO` (com `id`). Os pedidos de recuperação continuam em memória (`GuardarPedidosDeRecuperacaoComponent`). |
| Aluno — `PesquisarAlunos`, `DetalharAluno` (por `uid` ou `matriculaRA`), `CadastrarAluno`, `AlterarAluno`, `RemoverAluno`, `ConsultarMeuPerfilDeAluno`, `AlterarMeuPerfilDeAluno`; Pré-matrícula: `RealizarPreMatricula` | `erp.uniaura.services.web.aluno.<funcionalidade>.v1`, `services.web.preMatricula.realizarPreMatricula.v1` | Feitas. A turma do aluno passa a ser informada e devolvida por `turmaAtualUid` (o campo `turmaAtualId` da entidade continua `id`, tarefa da Fase 4). Os dois endpoints do perfil trocaram GET/PUT por GET/POST. |
| LGPD — `ExportarMeusDadosPessoais` | `erp.uniaura.services.web.lgpd.exportarMeusDadosPessoais.v1` | Feita; chama os serviços de perfil, mensalidades, notas e documentos. |

**Fase 4, item 6 (erros) — feito:** o pacote `erp.uniaura.exception` (`GlobalExceptionHandler`, `BusinessException`, `ResourceNotFoundException`, `ValidationException`, `ErrorResponse`) foi apagado e `LoginRateLimiter`, `TokenService` e `LocalStorageService` usam a `BusinessException` da cloudsupport. Efeitos: regra de negócio e login inválido passam de 400 para **422**; `@Valid` passa de 400 para **422** com a lista `fieldMessages` (o `lib/api.js` agora mostra essas mensagens); `IllegalArgumentException` passa de 400 para 500 com `tracking`. Isso fixa a divergência do manual em 422 para `@Valid`; confirmar com o dono da arquitetura.

Frontend desta rodada: `lib/auth.js`, `RecuperarSenha.jsx`, `MenuPerfilAluno.jsx` e `app/portal-do-aluno/cadastro/page.js` passaram a usar `app/remotes/uniaura/{autenticacao,aluno,preMatricula}/*Remote.js`; `lib/api/alunos.js` usa o adapter `criarApiDeCadastro`. Pastas `dto/auth` e `modules` do backend foram apagadas.

Mudanças de comportamento da Coordenação: o painel recebe `cursoUid` (antes `curso` por `id`) e as consultas viraram JPQL montado no serviço, sem o repositório antigo; `DetalharPlanoDeEnsino` exige que o professor logado seja o responsável (antes sem checagem); `RegistrarAtaDaReuniao` recebe presenças por `usuarioUid`.

Mudanças de comportamento do Financeiro: pix, boleto e detalhe passaram a exigir que a mensalidade seja do aluno logado (ou perfil da equipe financeira); antes qualquer usuário autenticado gerava cobrança de qualquer mensalidade. `RegistrarPagamento` continua só para o dono ou a equipe. A auditoria do pagamento ainda usa o `AuditoriaService` antigo (transitório, até Auditoria migrar). `LgpdService` e `RelatorioFinanceiroService` foram religados (LGPD chama `PesquisarMinhasMensalidadesServiceV1`; o relatório consulta `Mensalidade` pelo `EntityManager`, transitório).

Pendência de Biblioteca: o `RelatorioBibliotecaService` antigo passou a consultar `Exemplar` e `Multa` direto pelo `EntityManager` (transitório, vira funcionalidade quando Relatório migrar). No frontend, as 11 telas passaram a usar `app/remotes/uniaura/biblioteca/*Remote.js` e `lib/api/biblioteca.js` foi removido.

**Frontend dos cadastros da secretaria (Funcionário, Professor, Responsável):** as páginas `app/secretaria/{funcionarios,professores,responsaveis}` ficaram sem backend quando esses módulos migraram, porque a checagem de consumidores não olhou `lib/api/*`. Corrigido: `lib/api/cadastroUniaura.js` monta a API de cada cadastro sobre as funcionalidades novas (paginação `page/size/sort` → `de/qtd/ordem`, `uid` como `id`), e `CrudEntityPage` passou a buscar o cadastro completo antes de editar (a lista só traz o resumo e salvar apagaria CPF, telefone e nascimento). Regra daqui em diante: antes de apagar um módulo antigo, procurar o caminho em `frontend/src/lib/api/` além de `app/`.

**Entidades (manual, capítulo Persistência):** o manual só cita `@Getter`/`@Setter` nas entidades e manda manter os relacionamentos como `@ManyToOne(fetch = LAZY)`; por isso `@ManyToOne`/`@JoinColumn` ficam. `@Builder`, `@AllArgsConstructor` e `@NoArgsConstructor` saem de cada entidade assim que o último módulo antigo que a monta com `Entidade.builder()` migrar (já saíram das de Curso, Disciplina, Turma, Professor, Funcionário, Responsável, Comunicado, Material, Calendário, Biblioteca-configuração, Manifestação e do acompanhamento). Desvios do manual ainda abertos: chave estrangeira nomeada `alunoId` (manual: `aluno_id`), datas em `LocalDateTime` (manual: `OffsetDateTime`) e `@Column(unique = true)` do `uid` ausente. Os três mexem no banco e ficam para a Fase 4 (Liquibase).

**Exceções transitórias (remover quando cada módulo migrar):** os retornos de curso e de disciplina trazem também o `id` sequencial, porque Disciplina, Turma e Professor ainda recebem `cursoId`/`disciplinaId` por `id`. Ao migrar esses módulos, passam a usar `uid` e o campo `id` sai dos retornos.
Notas do piloto: o `@Ws` sem path tira a URL do pacote (`services.web.<grupo>.<funcionalidade>.v1`) e do nome da classe (`...WsV1`); a permissão ainda é `ROLE_ALUNO` (Fase 6 troca); o cálculo do semestre atual está duplicado com o `AlunoPerfilService` e vira `@Component` quando a segunda funcionalidade precisar dele.
### Ordem sugerida dos módulos
1. **Piloto (somente leitura):** Curso e Disciplina — inclui a nova `PesquisarDisciplinasDoAluno` (substitui o `cursos.json` lido no navegador).
2. **Autenticação:** login, refresh, alterar senha, recuperar senha (depende da D1).
3. **Aluno** (perfil, pré-matrícula) e **Usuário**.
4. **Acadêmico:** Turma, Matrícula, Nota, Frequência, Calendário, Comunicado.
5. **Biblioteca** (Livro, Exemplar, Empréstimo, Reserva, Multa, Configuração).
6. **Financeiro, Processo, Ouvidoria, Documento, Certificado.**
7. **Coordenação, TCC, Estágio, Avaliação, Relatórios, Auditoria, LGPD, Professor, Funcionário, Responsável.**

Ao terminar um módulo: apagar repositórios, services por entidade e controladores antigos dele.

## Fase 4 — Webservices (`@Ws`)

Para cada funcionalidade:
1. Classe `<Funcionalidade>WsV1 extends BaseWs`, anotada `@Ws`, **sem path**; o endpoint sai do nome: `/{prefixo}/nomeFuncionalidade.v1`.
2. Só `@GetMapping` (consulta) ou `@PostMapping` (altera dados); corpo em JSON com `@Valid @RequestBody`. Nada de PUT/DELETE/`@PathVariable`.
3. `@Operation(summary = ...)` obrigatório, com resumo das regras e descrição dos parâmetros; remover `@Tag`.
4. Nunca receber ou devolver o `id` sequencial: usar `uid`.
5. Segurança por anotação: `@IsAuthenticated`, `@HasAuthority`, `@HasAnyAuthority`, `@LoggedIn*`.
6. Ao fim da migração, remover o `GlobalExceptionHandler` próprio e o `BusinessException` do projeto; adotar os códigos do manual (200, 202, 400, 401, 403, 404, 422, 500) e `fieldMessages`/`tracking`.
   - Atenção: o manual diverge sobre o código das violações de `@Valid` (400 em um lugar, 422 em outro). Confirmar com o dono da arquitetura e fixar um.
7. Versionamento: mudança não retrocompatível clona todas as classes para `V2`; versões não se referenciam.

## Fase 5 — Rotinas (`jobs`)

1. Mover `MensalidadeAtrasadaJob`, `EmprestimoVencidoJob`, `ReservaExpiradaJob` e seus `Schedule` para `services.jobs.<assunto>.<funcionalidade>`.
2. Job só orquestra e chama o `@Service`; sem regra de negócio nem transação no Job.
3. Criar as tabelas `jobinstance`, `jobexecution`, `jobparam`, `jobconfigurations` (script Liquibase) e usar `cloudsupport.jobs.repository=jdbc`.
4. Habilitar agendamento em **uma só** instância (`cloudsupport.jobs.scheduling.enabled`).

## Fase 6 — Segurança

1. Trocar `ROLE_ALUNO`, `ROLE_ADMIN` etc. pelo formato `uniaura:grupo:privilegio` (ex.: `uniaura:aluno:perfil`, `uniaura:biblioteca:emprestar`). Papéis (RBAC) mapeiam para essas permissões.
2. O token passa a levar essas permissões na claim `roles`.
3. Definir `cloudsupport.auditing.auditor-jwt-claim` (por exemplo `user_id`).
4. Decisão D1 (login próprio mantido): documentar a exceção no README; não remover o `TokenService`.
5. Conferir `allow-paths`, CORS e a lista de rotas públicas.

## Fase 7 — Configuração e observabilidade

1. Alinhar `application.properties` ao que a biblioteca já define (remover duplicados, manter só diferenças justificadas).
2. Logging com Log4j2 e `build-info.properties`; Micrometer/Prometheus; Actuator com probes.
3. Segredos fora do repositório (variáveis de ambiente ou `application-local.properties`, já fora do Git).

## Fase 8 — Frontend

1. Criar a camada `app/remotes/<microsservico>/<grupo>/<funcionalidade>Remote.js`: uma função por endpoint, com `Networking.fetch`, `validateResponse` e exportação nomeada. Trocar as 60 chamadas diretas a `api()` por essas funções.
2. Estrutura de páginas: `app/(pages)/(client)/(protected|public)/...`, com `layout.js` raiz, `error.js` e `AuthRequired` no layout protegido.
3. Ambiente: `public/profile.json` e `useProfile()` no lugar de `BASE_API` fixo.
4. Trocar `notificar` por `useToast`, o guarda do `AppShell` por `AuthRequired`/`useAuth`, e o indicador de processamento por `useProcessing`.
5. Código: `async/await` → Promises; `||` → `??` quando for valor padrão; `export default` só onde o Next exigir; nomes de pasta/arquivo em camelCase (ver D4).
6. Dividir componentes com mais de 200 linhas (`cadastro` tem 1.531, `matriculas` 554, `SiteHeader` 505, `home` 481, `contato` 468).
7. Formulários com React Hook Form.
8. Remover os dados fixos (`dados.js`, `cursos.json` no navegador) à medida que o backend ganhar as funcionalidades.

## Fase 9 — Git, testes e documentação

1. Ramos `devNN` por demanda, merge `--no-ff`, sem rebase/squash, tag por entrega (`dev77.1`, `master.1`).
2. Cobertura mínima: um teste por funcionalidade (service) e um por endpoint crítico.
3. Atualizar o README com a estrutura de pacotes final e esta lista de decisões.

---

## Definição de pronto da migração (100%)

- [ ] Nenhum `JpaRepository`, `Page`/`Pageable`, DAO ou service por entidade no backend.
- [ ] Todo endpoint é `GET`/`POST` com nome `nomeFuncionalidade.vN`, `@Operation` e `uid`.
- [ ] Nenhum DTO com sufixo `DTO`; todos `Params`/`Retorno` + versão.
- [ ] Entidades em `persistence.entities`, com `uid`, `OffsetDateTime`, `Set`, sem cascade/OneToOne/ManyToMany.
- [ ] `BusinessException` e tratamento de erro da cloudsupport.
- [ ] Jobs em `services.jobs`, com repositório JDBC.
- [ ] Permissões `uniaura:grupo:privilegio` e decisão D1 aplicada.
- [ ] Frontend com `remotes`, `profile.json`, hooks da cloudsupport e sem dados fixos.
- [ ] Banco só por Liquibase; testes por funcionalidade; Git no fluxo do manual.

## Ouvidoria pública

- `registrarManifestacaoPublica.v1` (POST, sem login, em `allow-paths`): nome, CPF, e-mail, telefone, tipo e mensagem (até 20000 caracteres). Migração `002-manifestacao-publica.sql` torna `autorId` opcional e guarda os dados do solicitante. Sem rate limit/captcha ainda.

- `registrarMensagemDeContato.v1` (POST, sem login): Fale conosco grava em `mensagemContato` (migração `003-mensagem-contato.sql`).

## Portal do aluno com backend (letra A)

- Migração `004-atividades-complementares-e-inscricoes.sql`: tabelas `atividadeComplementar` e `inscricaoEvento`, coluna `eventoAcademico.vagas`.
- Atividades complementares: `registrarAtividadeComplementar`, `pesquisarMinhasAtividadesComplementares`, `removerAtividadeComplementar`, `consultarMeuProgressoDeAtividadesComplementares` (aluno) e `pesquisarAtividadesComplementares`, `analisarAtividadeComplementar` (admin e coordenador). Só horas APROVADAS contam.
- Eventos: `inscreverEmEvento`, `cancelarInscricaoEmEvento`, `pesquisarMinhasInscricoes`; `vagas` entra no cadastro/alteração/detalhe, e a pesquisa devolve `vagas` e `inscritos`.
- Turmas: `pesquisarMinhasTurmasDoSemestre` (alimenta a avaliação do docente) e `consultarMinhaGradeHoraria`, ambas a partir de `Matricula` ATIVA + `TurmaDisciplina` (componente `ListarTurmasDoAlunoComponent`).

## Atendimento (letra B)

- Migração `005-mensagem-contato-respondida.sql`: `mensagemContato.respondidaEm` e `respondidaPorId` (nulo = pendente) e índice de `uid`.
- Fale conosco, para ADMIN e SECRETARIA: `pesquisarMensagensDeContato` (filtro por situação e assunto), `detalharMensagemDeContato`, `marcarMensagemDeContatoComoRespondida`. Tela em `/secretaria/mensagens-de-contato`.
- Ouvidoria pública: `consultarManifestacaoPorProtocolo` (POST, em `allow-paths`; protocolo + CPF; mesma mensagem de erro para protocolo inexistente e CPF errado). Sem limite de requisições ainda (letra C).

## Limite de requisições (letra C, item 7)

- Migração `006-registro-de-requisicao.sql`: tabela `registroDeRequisicao` (chave + data) com índice por chave.
- `services/common/seguranca`: `LimitarRequisicoesComponent` (`limitarPorIp`, `limitarPorAlvo`), `RegistrarRequisicaoComponent` (transação própria, `REQUIRES_NEW`), `ObterIpDoClienteComponent` (X-Forwarded-For), `LimparRegistrosDeRequisicaoComponent` e `ExcessoDeRequisicoesException` (HTTP 429).
- Limites: registrarManifestacaoPublica, registrarMensagemDeContato e realizarPreMatricula 5/hora por IP; verificarCertificado 30/hora por IP; consultarManifestacaoPorProtocolo 20 por 15 min por IP e 5 por 15 min por protocolo.
- Job `limparRegistrosDeRequisicao` (de hora em hora) apaga registros com mais de 1 dia. `uniaura.limite-requisicoes.ativo=false` desliga o limite localmente.
- Fora do limite, por decisão: login e recuperação de senha.

## Jobs de aviso (letra D, itens 8 a 10)

- `avisarEmprestimosPrestesAVencer` (todo dia as 8h): e-mail a quem tem emprestimo ATIVO com devolucao prevista para daqui a 2 dias.
- `avisarMensalidadesAVencer` (todo dia as 8h30): e-mail ao aluno com mensalidade PENDENTE que vence daqui a 3 dias.
- `ExpirarReservasNaoRetiradasComponent` (ja existia, 3h30) agora avisa por e-mail o proximo da fila quando o exemplar passa para ele.
- `EmailService` ganhou `notificarEmprestimoPrestesAVencer`, `notificarMensalidadeAVencer` e `notificarReservaDisponivel` (implementados em `LogEmailService` e `SmtpEmailService`). Sem tabela nova: como cada job roda uma vez por dia e casa a data exata, cada item e avisado uma unica vez.

## Notificações e histórico escolar (letra E)

- Migração `007-notificacao.sql`: tabela `notificacao` (usuário, tipo, título, texto, link, `lidaEm`).
- `pesquisarMinhasNotificacoes`, `marcarNotificacaoComoLida`, `marcarTodasAsNotificacoesComoLidas` (qualquer usuário autenticado). `CriarNotificacaoComponent` grava na transação de quem chama.
- Quem gera notificação: mensalidade atrasada e a vencer, empréstimo atrasado e a vencer, reserva disponível, nota lançada e resposta da ouvidoria (quando visível e a manifestação tem usuário).
- `consultarMeuHistoricoEscolar` (aluno): notas, média ponderada pelo peso e frequência por disciplina, mais a média geral. O PDF continua sendo `emitirHistoricoEscolar`; a declaração de matrícula já existia em `emitirDeclaracaoDeMatricula`.
- Frontend: sino do portal lê as notificações reais (atualiza a cada 60 s); nova página `dashboard/academico/historico-escolar`.

## Login unico (pasta sistemas)

- Toda entrada no sistema passa por `/seguranca/login` (`app/seguranca/login/page.js`; a area se chamava `/sistemas` ate 2026-11-13, e `/sistemas/*` redireciona para `/seguranca/*`). Depois do login, `FormularioLogin` envia o usuario para o painel do perfil cadastrado (`dashboardDoPerfil` em `lib/auth.js`: ALUNO, PROFESSOR, COORDENADOR, SECRETARIA, BIBLIOTECARIO, FINANCEIRO, RESPONSAVEL, ADMIN).
- As telas de login antigas (`/login` e `/<area>/login`, incluindo `/portal-do-aluno/login`) foram removidas; `next.config.mjs` redireciona essas URLs para `/seguranca/login`. `TelaLoginPerfil.jsx` foi apagado por nao ter mais uso.
- Quem abre uma area que nao e a sua (`AppShell`) e mandado ao proprio painel; sem sessao, ao login unico. Sessao expirada (401 em `lib/api.js`) tambem volta para `/seguranca/login`.

## Prompt de melhorias (docs de 2026-11): decisoes E1 a E6

Decididas em 2026-11-10 adotando as recomendacoes do prompt (o usuario ja havia aceito "o que eu recomendar, seguindo a arquitetura").

| # | Tema | Decisao |
|---|---|---|
| E1 | Login proprio (D1) | Manter o `TokenService` e corrigir as falhas na Fase 1; planejar OIDC a medio prazo |
| E2 | Nomes de tabela e FK | Manter `aluno`/`alunoId` como excecao; tabelas novas seguem o manual |
| E3 | `LocalDateTime` para `OffsetDateTime` | Migrar por funcionalidade (Fase 6) |
| E4 | Rotas do site em kebab-case | Manter (SEO) |
| E5 | Repositorio de jobs | `jdbc` (Fase 5.6) |
| E6 | Codigo HTTP de `@Valid` | 422 (ja adotado) |

### Excecoes documentadas

| Regra do manual | Excecao | Justificativa | Condicao |
|---|---|---|---|
| Autenticacao OIDC | Login proprio com JWT (D1) | Sem IdP hoje | Fase 1 corrige as falhas |
| Tabelas com inicial maiuscula e FK `xxx_id` | Manter as tabelas existentes | Custo de migracao alto | Tabelas novas seguem o manual |
| `OffsetDateTime` em toda data | `LocalDate` para data civil | Nascimento e vencimento nao tem fuso | Instantes usam `OffsetDateTime` |
| URLs em camelCase (D4) | Site publico em kebab-case | SEO | Areas internas em camelCase |
| 422 para `@Valid` | 422 adotado | O proprio manual diverge | Confirmar com o dono da arquitetura |
| `RegistrarRequisicaoComponent` com `REQUIRES_NEW` | Manter | O registro da tentativa precisa sobreviver ao rollback | Documentar no Javadoc |
| HTTP 429 no limite de requisicoes | Manter 429 | Semantica HTTP padrao | Documentar |
| Conteudo institucional estatico no frontend | Manter `data/*` | Conteudo editorial raro de mudar | Sem regra de negocio |

### Fase 0 (rede de seguranca): andamento

- Feito: ESLint com as regras do manual como `warn` (`eqeqeq`, `no-alert`, `indent` 4, `await`, `import/no-default-export` com excecao dos arquivos do Next); `react-hooks/set-state-in-effect` rebaixada para `warn` (18 telas antigas); `npm run lint -- --quiet` passa sem erros. CI em `.github/workflows/ci.yml` (backend com SQL Server de servico + frontend lint e build); exige o segredo `MAVEN_SETTINGS_XML`.
- Feito: perfil `test` (`src/test/resources/application-test.properties`, banco separado por variaveis `UNIAURA_TEST_DB_*`), `TesteDeIntegracao (anotação)` (ignorada sem o banco de teste) e `TokenServiceTest` (caracterizacao dos tokens, sem banco).
- Feito (2026-11-11): testes de integracao no banco de teste `UniAuraErpDB_Test` (variaveis `UNIAURA_TEST_DB_*`): autenticacao e controle de acesso (13), financeiro (10), biblioteca (8), matricula (8), notas (9), TCC (15) e estagio (14), mais 51 de unidade/validacao. Suite: 128 testes, 0 falhas. Auxiliares em `src/test/java/erp/uniaura/suporte` (`ApiDeTeste`, `CriadorDeCenario`).
- Comportamentos atuais registrados em teste (comentados "a Fase X muda isto"): multa depende do status ATRASADA (3.2); cadastro de mensalidade aceita status PAGA (3.2); refresh token sem jti e reutilizavel (1.2); nota aceita para aluno nao matriculado e duplicada (3.3); nota da banca antes da defesa, dois TCCs e dois estagios em andamento, horas acima da carga total, estagio concluido com 0 horas (3.4).
- Achado para a Fase 4: o `@Valid` roda antes da permissao, entao POST com corpo invalido e sem token recebe 422 (com as mensagens dos campos) em vez de 401.
- Achado: a tabela `configuracaoBiblioteca` nascia vazia num banco novo; migracao 008 insere valores INICIAIS (3 emprestimos, 2 renovacoes, 7 dias aluno, 15 professor, R$ 1,00/dia), editaveis em biblioteca/configuracoes. Nao sao politica definida.
- Pendente: segredo `MAVEN_SETTINGS_XML` no GitHub para o CI rodar. Concorrencia (duas threads) fica para a Fase 2.
- Nota: nao existe regra nativa do ESLint para `prefer-nullish-coalescing` sem TypeScript; fica para a Fase 9.1.

### Fase 1 (seguranca critica): andamento

- **1.1 Recuperacao de senha (feito, 2026-11-12):** `codigoSimulado` removido da resposta e da tela; codigo de 8 caracteres (32^8) enviado so por e-mail (`EmailService.enviarCodigoDeRecuperacao`); pedidos na tabela `PedidoRecuperacaoSenha` (migracao 009, so o hash BCrypt do codigo) no lugar do `ConcurrentHashMap`; limite por IP (10/h) e por e-mail (5/h) que nao e zerado por nova solicitacao; 5 erros invalidam o pedido; resposta neutra e mesma mensagem em todas as falhas; usuario inativo nao redefine. 14 testes.
  - Pendente: revogar refresh tokens ao redefinir (depende da 1.2); enviar o e-mail so apos o commit (2.4).
- **1.6 Segredos e configuracao (feito, 2026-11-12):** `AdminSeeder` sem senha no codigo nem no log (`UNIAURA_ADMIN_EMAIL`/`UNIAURA_ADMIN_SENHA`, minimo 12 caracteres, so sem nenhum admin); `security.jwt.secret` sem valor padrao e com validacao de 32 caracteres (`TokenService.validarSegredo`); Swagger desligado no arquivo base e ligado so no `application-local.properties`; `LogEmailService` so nos perfis `local` e `test`; `setup-database.sql` sem senha e sem `db_owner`; README sem a senha do admin.
- **1.4 Bloco 1 – TCC e estagio (feito, 2026-11-17):** `VerificarAcessoAoTccComponent` e `VerificarAcessoAoEstagioComponent` passam a exigir vinculo: professor so ve TCC em que e orientador, coorientador ou membro de banca, e estagio que orienta; aluno so o proprio; recusa devolve 422 "nao encontrado" (sem revelar existencia). `detalhar`, `pesquisar` (TCC, membros da banca, estagio) e `analisarRelatorioDeEstagio` recebem o uid do JWT (`@LoggedInUserId`); as listagens filtram por vinculo. Coordenador ainda nao e limitado ao proprio curso (Bloco 4: precisa de tabela `CoordenadorCurso`). Testes: `TccAcessoPorVinculoIntegracaoTest` (10) e `EstagioAcessoPorVinculoIntegracaoTest` (7). Suite completa com banco de testes: 210 testes, 0 falhas, 0 pulados.
- **1.4 Bloco 2 – turma, notas, frequencia, atividades, materiais (leituras feitas, 2026-11-17):** `VerificarAcessoAoAlunoComponent` (admin/coordenacao/secretaria todos; aluno o proprio; responsavel os vinculados; professor quem estuda em turma onde leciona) e `VerificarAcessoATurmaComponent` (professor precisa lecionar na turma, ou ser o responsavel pela disciplina; aluno/responsavel precisam de matricula ATIVA ou CONCLUIDA). Aplicados em notas (aluno, turma/disciplina, boletim), frequencia (aula, percentual, resumo), atividades (detalhe, listagem, entregas do aluno), materiais (detalhe, listagem) e turma (detalhe, alunos, disciplinas). `pesquisarTurmas` filtra as turmas do professor; `pesquisarComunicados` mostra ao professor so os proprios e os gerais/de professores. Recusa: 422 "Aluno/Turma nao encontrado(a)". Testes: `TurmaAcessoPorVinculoIntegracaoTest` (11). Comunicados: o professor so publica/altera para turma em que leciona (`ComunicadoAcessoPorVinculoIntegracaoTest`, 5). Suite completa: 226 testes, 0 falhas, 0 pulados. Limite: varios endpoints nem aceitam o perfil ALUNO (403), e o vinculo do responsavel nao tem teste HTTP.
- **1.4 Bloco 3 – dados pessoais e privilegio (feito, 2026-11-18):** `detalharAluno` e `pesquisarAlunos` exigem vinculo para o professor (so alunos de turmas onde leciona) e omitem CPF, telefone, nascimento e observacoes para ele; `detalharProfessor` mostra dados pessoais so ao proprio professor. `VerificarPermissaoSobreCargoComponent`: so o ADMIN cria, promove, altera ou remove funcionario com cargo ADMIN ou COORDENADOR (cadastrar/alterar/removerFuncionario). Decisao: COORDENADOR conta como cargo privilegiado. Testes: `DadosPessoaisEPrivilegioIntegracaoTest` (12). Suite completa: 238 testes, 0 falhas, 0 pulados. Pendente da 1.4: Bloco 4 (coordenador x curso, depende da tabela `CoordenadorCurso`).
- **1.5 Uploads e arquivos (feito, 2026-11-18):** o handler publico `/files/**` (`StorageWebConfig`) foi removido; um teste-sonda mostrou que antes qualquer pessoa lia um RG pela URL, sem token. Novo `baixarArquivo.v1` (autenticado) serve so caminhos que existem no banco e aplica a regra do registro dono (`VerificarAcessoAoArquivoComponent`): documento = aluno dono + equipe; entrega de atividade = aluno, professor da atividade, coordenacao; TCC/estagio = vinculo existente; material = vinculo com a turma; capa de livro = qualquer autenticado. Resposta como anexo, `nosniff`, `no-store`. `PoliticaDeArquivos`: extensoes e tamanho por categoria (documentos/relatorios 10 MB, capas 5 MB, materiais/entregas 25 MB, TCC 50 MB) e conferencia da assinatura real do arquivo (pdf, jpg, png, webp, zip/office, txt sem byte nulo); recusa html, svg, exe, dupla extensao e conteudo que nao combina com a extensao. `LocalStorageService`: arquivo gravado em transacao desfeita e apagado; remocao so apos o commit. `linkUrl` de material so aceita http/https com host. Nenhuma tela do frontend consome `arquivoUrl` hoje; quando precisar, chamar `/uniaura/baixarArquivo.v1?caminho=...` com token (1.7). Testes: `ArquivosIntegracaoTest` (10) e `LocalStorageServiceTest` (9). Suite completa: 257 testes, 0 falhas, 0 pulados. Pendente: antivirus (nao ha) e storage fora do disco local (S3) ficam para a fase de infra.
- **1.7 Seguranca do frontend (parcial, 2026-11-18):** `useDisciplinasDoSemestre` guardava a consulta em variavel de modulo; quem entrasse sem recarregar a pagina veria o curso do usuario anterior. O cache agora e identificado pelo uid e descartado ao fim da sessao (`lib/sessao.js`, sem imports, usado por `auth.js` e `api.js` para evitar importacao circular); a chave `usuarioId`, que ninguem lia, deixou de ser gravada. `next.config.mjs` envia CSP, `nosniff`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy`, COOP e HSTS (so em producao) e esconde `X-Powered-By`; confirmado em `next start`. CSP sem nonce, de proposito (com nonce o site publico deixaria de ser estatico): mantem `'unsafe-inline'` em script-src por causa do Next e do script do tema, entao NAO barra script injetado; limita o estrago (fetch so para a propria origem e viacep, imagens e formularios so para a propria origem, sem embutir o site). `react/no-danger` virou erro; os 4 usos existentes renderizam so dados estaticos do repositorio e tem excecao comentada. Build de producao: 130 paginas estaticas, 0 erros de lint. PENDENTE: tokens em `localStorage` (um XSS os le). Solucao recomendada: refresh token em cookie httpOnly + SameSite=Strict e access token so em memoria (muda renovarToken/logout no backend e api.js/auth.js no frontend); aguardando decisao.
- **Fechamento da Fase 1 (2026-11-18):** suite completa com banco de testes: 270 testes, 0 falhas, 0 pulados. Entregas deste fechamento: (a) 1.4.2 `AlterarAtividade` e `AlterarMaterial` so movem o conteudo para uma disciplina de que o professor e o responsavel; `CadastrarAula` so deixa ADMIN/COORDENADOR registrar aula em nome de outro professor; (b) 1.4.5 remover funcionario, aluno, professor ou responsavel desativa o `Usuario` e revoga os refresh tokens (`DesativarUsuarioComponent`; o usuario nao e apagado porque auditoria e historico apontam para ele); (c) 1.2.7 `LoginRateLimiter` saiu da memoria para o banco (`RegistroDeRequisicao` + `sp_getapplock`): 5 tentativas por e-mail em 15 min, contadas ANTES de conferir a senha, login certo zera o contador, caixa do e-mail normalizada, 429 ao estourar; teste com 12 logins paralelos prova que so 5 chegam a conferir a senha. ACHADO: com `@Transactional` externo no login e `REQUIRES_NEW` no limite, 12 logins simultaneos esgotaram o pool de 10 conexoes e travaram por 30 s; `AutenticarUsuario` ficou sem `@Transactional` e `RegistrarRefreshTokenComponent` ganhou a propria. Os formularios publicos (contato, ouvidoria, pre-matricula, recuperacao de senha, verificacao de certificado) tem o mesmo desenho (servico `@Transactional` chamando o limite em `REQUIRES_NEW`): tratar na Fase 2.
- **Itens da Fase 1 NAO feitos (carregados para o backlog, nao fechados):** (1) 1.7.2 tokens em `localStorage`: refresh token em cookie httpOnly + SameSite=Strict e access token so em memoria (muda `renovarToken`/logout no backend e `api.js`/`auth.js`); (2) 1.4 Bloco 4: coordenador limitado ao proprio curso (tabela `CoordenadorCurso` + tela no admin; hoje qualquer coordenador age sobre qualquer curso; `VerificarPermissaoDeEdicaoDoPlano`, `AvaliarPlanoDeEnsino`, reunioes do colegiado, `AlocarProfessorNaTurmaDisciplina`, `DefinirProfessorRegenteDaTurma`, `AlterarCurso`/`AlterarDisciplina`, `ConsultarPainelDaCoordenacao`); (3) endpoint de logout que revoga o refresh token; (4) captcha no formulario publico (depende do provedor e das chaves); (5) troca de senha obrigatoria do admin no primeiro acesso (coluna + tela); (6) 1.4.4 mensagens uniformes em `DetalharProcesso`/`DetalharManifestacao`; (7) 1.7.3 modulos de `app/page.js` a partir das permissoes do token; (8) 1.7.4 script inline do `layout.js` sem `unsafe-inline`; (9) 1.7.5 SVG em string trocado por componentes; (10) rotacao do token do GitLab e da senha do login SQL (acao do dono).
- **Fase 2 – Concorrencia e transacoes (em andamento, 2026-11-22):**
  - **2.1 feito:** `ObterLockExclusivoComponent` (`services.common.concorrencia`): `sp_getapplock` com dono "Transaction", `Propagation.MANDATORY`, espera de 5 s, `BusinessException` "Outra operacao esta em andamento" no timeout. Chave `uniaura:<assunto>:<recurso>:<id>`. O limite de requisicoes (`RegistrarRequisicaoComponent`) passou a usa-lo. REGRA DE USO: o lock vem ANTES de carregar a entidade; entidade carregada antes do lock pode estar velha no cache do Hibernate (no emprestimo, o exemplar vem por uid ou codigo de barras, entao a chave e o uid resolvido e ha `em().refresh`).
  - **2.2 parcial:** lock aplicado em pagamento da mensalidade (`mensalidade:<uid>`), matricula (`matricula:aluno:<uid>` e depois `matricula:turma:<uid>`, ordem fixa contra deadlock), emprestimo (`emprestimo:exemplar:<uid>` e `emprestimo:usuario:<uid>`), reserva (`reserva:livro:<uid>`), inscricao em evento (`evento:<uid>`) e cadastro de usuario (`usuario:email:<e-mail>` e `usuario:cpf:<digitos>`). `CriarUsuarioComponent` passou a checar CPF (so digitos, `ConsultarUsuarioComponent.porCpf`).
  - **Prova dos testes:** `ConcorrenciaIntegracaoTest` (6 testes, 6 threads cada). Com o lock: passam. Com o lock desligado de proposito (experimento, removido): os 6 falham mostrando o defeito real (6 emprestimos do mesmo exemplar, turma de 2 vagas com 6 alunos, 4 matriculas ativas do mesmo aluno, todas as reservas na posicao 1, evento de 1 vaga com 3 inscricoes, pagamento duplo).
  - **Desvio da tabela do prompt:** protocolos de processo e ouvidoria NAO ganharam lock: o sufixo e aleatorio de 8 caracteres (cerca de 3,8e11 combinacoes) e a defesa contra repeticao e o indice unico, que ja existe (`manifestacao.protocolo`, `processo.protocolo`).
  - **2.3 parcial:** a maioria dos indices unicos do prompt JA existia no esquema inicial (usuario.email, aluno.matriculaRA, livro.isbn, exemplar.codigoDeBarras, turma.codigo, disciplina.codigo, protocolos, frequencia por aula e aluno, entrega por atividade e aluno, inscricao por evento e usuario). Faltava `usuario.cpf`: migracao `012-cpf-unico-do-usuario.sql` (indice unico filtrado por nao nulo, com PRECONDICAO que para a subida se ja houver CPF repetido; no banco de testes havia 678 linhas repetidas, artefatos dos proprios testes, e foram limpas). Quem tiver CPF repetido em outro banco precisa resolver os cadastros antes de subir. Limite: o indice so pega CPF repetido com a MESMA formatacao; a checagem do componente compara so os digitos. NAO criado: indice de `Nota` por aluno, disciplina, periodo e tipo: `NotaIntegracaoTest.mesmaNotaPodeSerLancadaDuasVezes` documenta de proposito que repetir a nota e aceito, e o indice impediria duas provas no mesmo bimestre; decisao do dono. Pendente: converter a violacao de unicidade do banco em `BusinessException` amigavel (hoje so a checagem previa cobre).
  - **Testes:** `CriadorDeCenario.liberarCpf` tira o CPF de quem o tinha antes (os testes de autenticacao reusam CPFs fixos). Suite completa: 276 testes, 0 falhas, 0 pulados.
  - **ACHADO (tratado logo abaixo):** os formularios publicos (contato, ouvidoria, pre-matricula, recuperacao de senha, verificacao de certificado) sao `@Transactional` e chamam o limite em `REQUIRES_NEW`; sob carga igual ao tamanho do pool (10 conexoes) isso trava como o login travou (ver Fechamento da Fase 1).
  - **Formularios publicos sob carga (feito, 2026-11-22):** teste `FormulariosPublicosSobCargaIntegracaoTest` (16 envios simultaneos, limite ligado) FALHOU antes da correcao (119 s, `CannotCreateTransactionException`, pool de 10 conexoes esgotado) e PASSA depois (40 s, 5 aceitos e 11 barrados com 429, nenhum 500). Causa: o servico `@Transactional` segurava uma conexao e o limite (`REQUIRES_NEW`) pedia a segunda. Correcao em 8 servicos (contato, verificarCertificado, consultarManifestacaoPorProtocolo, registrarManifestacaoPublica, realizarPreMatricula, confirmarPreMatricula, solicitarRecuperacaoDeSenha, redefinirSenha): o metodo publico ficou SEM transacao, aplica o limite e chama o trabalho (metodo privado `...EmTransacao`) por `ExecutarEmTransacaoComponent` (`executar`, `executarSemRetorno`, `executarSomenteLeitura`, `executarConfirmandoMesmoQuandoNegocioRecusa`). A variante "confirmando mesmo quando o negocio recusa" substitui o `noRollbackFor = BusinessException` de `confirmarPreMatricula` e `redefinirSenha` (a contagem de erros precisa ser gravada mesmo na recusa). Limite: so o contato tem teste de carga proprio; os outros 7 receberam a mesma transformacao e tem testes funcionais. Suite completa: 277 testes, 0 falhas, 0 pulados. REGRA DA CASA: servico que chama `LimitarRequisicoesComponent` NAO pode ter `@Transactional` externo.
  - **2.4 E-mail so apos o commit (feito, 2026-11-22):** `EmailAposCommitPostProcessor` (`BeanPostProcessor`) embrulha qualquer `EmailService` num proxy: com transacao em curso o envio vira `afterCommit` (rollback = o e-mail nunca sai); sem transacao, envia na hora; falha de envio depois do commit so vai para o log. Cobre os 9 chamadores (nota, recuperacao de senha, pre-matricula, senha temporaria, jobs de cobranca e de emprestimo) e qualquer metodo futuro da interface. Testes: `EmailAposCommitPostProcessorTest` (5, unitario) e `EmailNoContextoIntegracaoTest` (prova que o `EmailService` injetado no contexto real e o proxy). A remocao fisica de arquivos ja foi feita na 1.5. NAO feito: tabela de saida (outbox) com reenvio e auditoria; hoje, se o servidor cair entre o commit e o envio, o e-mail se perde.
  - **2.5 Transacao x metodo HTTP (feito, 2026-11-22):** `emitirCertificadoDeConclusao`, `emitirDeclaracaoDeMatricula` e `emitirHistoricoEscolar` gravam a emissao e a auditoria: GET virou POST (corpo JSON; nenhum teste nem tela os chamava). `gerarBoletoDaMensalidade` e `gerarPixDaMensalidade` nao gravam nada: renomeados para `obterBoletoDaMensalidade` e `obterPixDaMensalidade` (continuam GET e `readOnly`); o `expiraEm` do Pix continua nao guardado (se for guardado, vira POST). `ExportarMeusDadosPessoais` gravava auditoria com `readOnly = true`: o `readOnly` saiu e continua GET como EXCECAO consciente (consulta do proprio titular, LGPD, so efeito e a auditoria; esta em `GetNaoGravaTest.EXCECOES`). Os POST com `readOnly` do prompt (`autenticarUsuario`, `renovarToken`, `solicitarRecuperacaoDeSenha`) ja foram tratados nas Fases 1.2 e 2 (transacao de escrita); `consultarManifestacaoPorProtocolo` continua POST com `readOnly` de proposito, para nao expor o protocolo na URL. REGRA AUTOMATICA: `GetNaoGravaTest` varre todos os `@Ws` (precisa de `cloudsupport.annotations.enabled=true` no ambiente do varredor) e falha se algum GET tiver servico `@Transactional` sem `readOnly`; trava de sanidade exige mais de 50 endpoints GET. Suite completa: 284 testes, 0 falhas, 0 pulados.
  - **2.2 segunda parte (feito, 2026-11-24):** lock aplicado, sempre ANTES da leitura que decide, em: entrega de atividade e avaliacao de entrega (a MESMA chave `entrega:atividade:<uid>:aluno:<uid>`, e a avaliacao faz `em().refresh(entrega)` depois do lock); analise de relatorio de estagio (`relatorio-estagio:<uid>`, com refresh); analise de atividade complementar; plano de ensino (`plano-de-ensino:turma-disciplina:<uid>`); codigo de turma (cadastro e alteracao), codigo de disciplina, ISBN (cadastro e alteracao), codigo de barras do exemplar; os geradores aleatorios de codigo de barras e de RA travam o candidato sorteado dentro do laco. Teste `ConcorrenciaDeCadastrosIntegracaoTest` (5 testes, 6 threads): passam com o lock e os 5 FALHAM com o lock desligado de proposito (experimento, linha removida e conferida com grep). DEFEITO ENCONTRADO: duas aprovacoes simultaneas do mesmo relatorio de estagio somavam as horas duas vezes (unico caso em que o defeito gravava dado errado, nao so um erro 500). Sem o lock, entrega, plano, turma e livro duplicados saiam como erro 500 do banco. Suite completa: 289 testes, 0 falhas, 0 pulados.
  - **2.2 NAO coberto (por escolha, com o motivo):** convocacoes e vinculos (`ConvocarParticipanteDaReuniao`, `ConvocarMembroDaBanca`, `VincularAlunoAoResponsavel`, `AdicionarDisciplinaAoProfessor`, `AdicionarDisciplinaNaTurma`), `RegistrarAvaliacaoDocente` e `CadastrarAcompanhamentoEspecial`: todos ja tem indice unico no banco (`ukParticipanteReuniao`, `ukBancaTccMembroTccProfessor`, `ukResponsavelAluno`, `ukProfessorDisciplina`, `ukTurmaDisciplina`, `ukAvaliacaoDocenteAlunoTurmaDisciplina`), entao o risco e uma resposta 500 no lugar de uma mensagem amigavel, nao dado corrompido. Tratar junto com a conversao geral de violacao de unicidade em `BusinessException` (2.3, pendente).
- **Fechamento da Fase 2 (2026-11-25):** suite completa com banco de testes: 289 testes, 0 falhas, 0 pulados. Feito: 2.1 (componente de lock); 2.2 nos fluxos de contencao real (pagamento, matricula, emprestimo, reserva, evento, usuario por e-mail e CPF, entrega e avaliacao de atividade, horas de estagio, atividade complementar, plano de ensino, codigos de turma e de disciplina, ISBN, codigo de barras, geradores de RA e de codigo de barras), todos com teste de duas ou mais threads que FALHA sem o lock; 2.3 indice unico de CPF (os demais ja existiam); 2.4 e-mail apos o commit; 2.5 GET x POST x readOnly, com regra automatica (`GetNaoGravaTest`); alem do pedido, o travamento do pool nos formularios publicos. CRITERIOS DE ACEITE: "testes de concorrencia provam que nao ha pagamento duplo, lotacao estourada, emprestimo duplicado" = atendido; "nenhum e-mail ou storage antes do commit" = atendido (e-mail na 2.4, arquivos na 1.5); "todo GET e readOnly e toda escrita e POST" = atendido, com UMA excecao consciente (exportacao LGPD) e o aviso de que o teste so enxerga servicos `@Transactional` (um GET que grave por outro caminho nao seria pego).
- **Itens da Fase 2 NAO feitos (backlog, nao fechados):** (1) indice unico de `Nota` por aluno, disciplina, periodo e tipo: um teste do dono documenta de proposito que repetir a nota e aceito; decisao do dono; (2) tabela de saida (outbox) de e-mails com reenvio e auditoria: hoje um e-mail se perde se o servidor cair entre o commit e o envio; (3) conversao generica de violacao de unicidade do banco em `BusinessException`: o Cloudsupport so mapeia `BusinessException` e erros de validacao, entao uma violacao vira 500 generico; resolver sem gambiarra exige um aspecto com ordem por fora da transacao; RISCO RESIDUAL ACEITADO: nos fluxos sem lock (convocacoes e vinculos, avaliacao docente, acompanhamento especial) o banco impede o dado duplicado e o efeito de uma corrida e um 500 no lugar de um 422; (4) teste de carga proprio para 7 dos 8 formularios publicos (so o contato tem); (5) `expiraEm` do Pix nao e guardado.
- **Fase 3.1 Biblioteca (feito, 2026-11-25):** `BibliotecaRegrasIntegracaoTest` (13 testes; 11 FALHAVAM antes das correcoes, 2 sao de sanidade). 3.1.1: exemplar `RESERVADO` sai para o titular da reserva com exemplar a espera (`prazoRetirada` preenchido) e so para ele; a reserva do titular vira `ATENDIDA`. 3.1.2: emprestimo atrasado nao renova (antes a renovacao zerava o atraso e a multa devida). 3.1.3: so reserva `AGUARDANDO` cancela (o prompt diz `ATIVA`; o nome real no codigo e `AGUARDANDO`); se o titular tinha exemplar reservado, ele passa ao proximo da fila ou fica `DISPONIVEL`. 3.1.4: exemplar com emprestimo em aberto nao muda de status; localizacao ausente nao apaga a existente. 3.1.5 e 3.1.9: `DestinarExemplarNaFilaComponent` e a unica regra de "para quem vai o exemplar que ficou livre", usada por devolucao, expiracao e cancelamento; pula quem ja tem exemplar a espera (antes, dois exemplares devolvidos iam os dois para o primeiro da fila); a devolucao passou a avisar o titular por e-mail e notificacao (antes so a expiracao avisava). 3.1.6: o `@CacheEvict` apagava a chave errada e a configuracao velha ficava no cache (teste: esperava 11, veio 7); agora `allEntries = true` e o cache guarda `ParametrosDaBiblioteca` (objeto imutavel), nao a entidade. 3.1.7: `PesquisarMultas` sem status devolve todas (o padrao era so as pendentes: se alguma tela do frontend dependia disso sem mandar o status, passa a ver todas). 3.1.8: nao se reserva o livro que o usuario ja tem emprestado. Suite completa: 302 testes, 0 falhas, 0 pulados.
  - **Falta na Fase 2:** os outros fluxos da tabela 2.2 (codigo de barras e ISBN, horas de estagio, plano de ensino unico, convocacoes e vinculos, cadastros unicos de turma/disciplina/RA/avaliacao docente/acompanhamento, entrega e avaliacao de atividade); 2.4 (e-mails e jobs apos o commit; a remocao de arquivos ja foi feita na 1.5); 2.5 (GET/POST x transacao).
  - Desvio do prompt: `spring.profiles.active=local` virou `spring.profiles.default=local` (o padrao some assim que `SPRING_PROFILES_ACTIVE` e definido, e sem o arquivo local a aplicacao nao sobe). Decisao a confirmar.
  - Pendente: troca de senha obrigatoria no primeiro acesso do admin (precisa de coluna e tela); trocar a senha do login SQL ja exposta no historico do Git (acao do dono do banco).
- **1.2 Tokens (feito, 2026-11-13):** tabela `RefreshToken` (migracao 010, so o hash SHA-256 do `jti`); refresh de uso unico com rotacao; reuso de token ja usado encerra todas as sessoes; sessoes encerradas ao trocar/redefinir a senha, desativar o usuario e mudar perfil/e-mail/senha em `alterarUsuario`; usuario vem da tabela e nao do e-mail do JWT; 401 (`NaoAutenticadoException`) para token invalido/expirado/de outro tipo; expiracao em UTC (`Instant`); login trata `AuthenticationException` inteira (inativo/bloqueado com a mesma mensagem e contando no limite); access token de 30 min com renovacao automatica em `frontend/src/lib/api.js` (uma renovacao por vez, Web Locks entre abas, repete a chamada uma vez). 16 testes novos.
  - **uid nos tokens (feito, 2026-11-13):** o JWT leva o uid no `subject` e na claim `user_id` (nome fixo: e a claim que o `@LoggedInUserId` da Cloudsupport le), sem o id sequencial e sem o e-mail; os 91 endpoints resolvem o usuario por `BuscarUsuarioComponent.buscarAutenticadoPorUid`; `buscarPorUsuarioUid` (aluno, professor, responsavel); usuario sem uid nao recebe token. Quem esta logado precisa entrar de novo.
  - Pendente: endpoint de logout que revogue o refresh token (hoje sair so apaga a sessao do navegador); `alterarMeuPerfil`/exclusao de usuarios ja cobertos pelo `on delete cascade`.
- Suite: 170 testes, 0 falhas.

## Decisao E7 (2026-11-13): sistemas dentro do UniAura

Proposta do dono do projeto, ajustada na conversa. **Ainda nao implementada**: so a renomeacao `/sistemas` para `/seguranca` foi feita; o restante entra depois da Fase 1 e antes das Fases 4 e 5.

- **O repositorio e uma familia de sistemas.** Cada sistema tem prefixo `uni` e pacote proprio: `erp.uniaura.<sistema>.persistence...` e `erp.uniaura.<sistema>.services...` (a Cloudsupport aceita: o pacote antes de `.services.web.` e livre).
- **Sistemas de pessoa** (`unialuno`, `uniprof`, `unicoord`) guardam os casos de uso daquela pessoa (Ws, Service, Params, Retorno). **Sistemas de capacidade** (`unibibli`, `uniouvi`, `unitcc`, `uniestag`, `uniespecial`, `unips`, `unifin`, `unisec`, `unirh`, e depois `unilog`, `unipa`, `unidoc`, `unijur`, `unidev`, `unisuporte`) guardam o dominio.
- **Camada de dominio compartilhada:** `unicore` (usuario, login, notificacao, auditoria, LGPD, cadastros-base: Usuario, Aluno, Professor, Curso, Turma...) e `uniacad` (diario de classe: matricula, nota, frequencia, atividade, material, plano de ensino, calendario).
- **Regra de dependencia (a ser imposta por teste ArchUnit):** sistema de pessoa usa dominio; dominio nunca usa sistema de pessoa; sistema de pessoa nunca usa outro sistema de pessoa. Hoje ha violacoes (ex.: `ExportarMeusDadosPessoais` importa cinco funcionalidades).
- **Nomes:** `unifin` (financeiro do aluno) e `unirh` (recursos humanos) sao sistemas distintos. Secretaria: `unisec` ou `unicom` (a decidir). Sistemas sem codigo hoje nao ganham pasta vazia.
- **Rotas do frontend:** `/uniaura/app/uni<sistema>/...` e `/uniaura/app/web/...` para o site publico. Mapa: `portal-do-aluno` para `unialuno`, `professor` para `uniprof`, `coordenacao` para `unicoord`, `secretaria` para `unisec`, `biblioteca` para `unibibli`, `financeiro` para `unifin`. Redirecionamentos permanentes das URLs antigas. A API do backend segue em `/uniaura/...` (independente das rotas do frontend).
- **`/sistemas` virou `/seguranca`** (login unico, permissoes, confirmacao de cadastro): e a porta de entrada da plataforma, nao um sistema de negocio. `/sistemas/*` redireciona para `/seguranca/*`.
- **Permissoes** (Fase 4) passam a usar o sistema como microsservico: `unibibli:emprestimo:registrar`.
- **1.3 Pre-matricula publica (feito, 2026-11-17):** usuario nasce INATIVO e so ativa pelo link de confirmacao (endpoint publico `confirmarPreMatricula`, token de 256 bits de uso unico, 48 h, so o hash SHA-256 no banco; tabela `ConfirmacaoDeCadastro`, migracao 011); o link vai para o e-mail PESSOAL; resposta neutra (igual para cadastro novo, e-mail/CPF ja cadastrado e reenvio) e RA so mostrado apos a confirmacao; cadastro pendente repetido reenvia o link ao e-mail pessoal ja guardado e invalida o anterior; limite por IP (5/h), por e-mail (3/h) e por CPF (3/h); senha de 8 a 100 caracteres com letras e numeros; CPF validado pelos digitos verificadores; IP do limite vem so de `getRemoteAddr()` (Tomcat `remoteip` confia no `X-Forwarded-For` so do proxy local); limite com trava `sp_getapplock` por chave. 15 testes de integracao + 4 do IP + 1 de concorrencia (20 requisicoes simultaneas, passam exatamente 5) + 3 com o limite LIGADO.
  - **Defeito corrigido durante a 1.3:** a primeira versao da trava devolvia `-999` em TODA chamada (o `sp_getapplock` com dono `Transaction` exige transacao aberta, e o driver so a abre no primeiro comando que toca uma tabela). Os testes nao pegavam porque o limite fica desligado neles; por isso existe agora um teste com o limite ligado. Correcao: consulta vazia a propria tabela antes da trava. Um `BEGIN TRANSACTION` manual foi descartado (`@@TRANCOUNT` = 2, o commit do JDBC desfaz so um e a trava vaza na conexao do pool).
  - **Regra para testes de integracao:** nao usar `@TestPropertySource`, `@MockitoBean` nem `@DirtiesContext`. Uma configuracao diferente sobe um segundo contexto na mesma JVM e o `cloudsupport.persistence.PersistenceContext` (estado estatico) passa a apontar para ele, quebrando os testes seguintes ("no transaction is in progress"). Para ligar o limite, o teste altera o campo do bean e o restaura.
  - Pendente: captcha (exige conta e chaves do hCaptcha/Turnstile; decisao do dono); job para apagar cadastros nunca confirmados (Fase 5); troca de senha obrigatoria no primeiro acesso do admin.
- Suite: 193 testes, 0 falhas (2026-11-17).
