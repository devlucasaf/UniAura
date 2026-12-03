<img
    width=100%
    src="https://capsule-render.vercel.app/api?type=waving&color=A020F0&height=120&section=header"
/>


<p align="center">
    <img 
        src="https://img.shields.io/badge/status-em%20desenvolvimento-yellow?style=for-the-badge" 
    />
    <img 
        src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" 
    />
    <img 
        src="https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" 
    />
    <img 
        src="https://img.shields.io/badge/SQL%20Server-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white" 
    />
    <img 
        src="https://img.shields.io/badge/Next.js-16-000000?style=for-the-badge&logo=nextdotjs&logoColor=white" 
    />
    <img 
        src="https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black" 
    />
    <a href="https://cloudsupport.dev/manual/introducao/" target="_blank" rel="noopener noreferrer">
        <img 
            src="https://img.shields.io/badge/arquitetura-cloudsupport-1E40AF?style=for-the-badge" 
            alt="Cloudsupport"
        />
    </a>
    <img 
        src="https://img.shields.io/badge/license-MIT-A020F0?style=for-the-badge" 
    />
</p>



# UniAura — ERP Acadêmico Universitário

ERP de uma universidade fictícia, a **UniAura**. Reúne o site institucional (cursos de graduação,
matrículas, contato) e o sistema interno: alunos, professores, turmas, disciplinas, notas,
frequência, biblioteca, financeiro, coordenação, ouvidoria e comunicação.

---

## 🧱 Stack

### Backend
- **Java 17** + **Spring Boot 3.5**
- **Arquitetura Cloudsupport** (`cloudsupport-parent` 1.19.1): cada funcionalidade é um `@Service` exposto por um `@Ws`, em URLs `/api/uniaura/<funcionalidade>.v1`; jobs com `@Job`/`@Schedule`
- **Spring Web**, **Spring Data JPA**, **Spring Security** (Resource Server JWT), **Spring Validation**, **Spring Mail**, **Spring Cache** (Caffeine)
- **SQL Server** (driver `mssql-jdbc`)
- **Liquibase** (`backend/src/main/resources/db/changelog`) cria e altera o banco; o Hibernate roda com `ddl-auto=validate`
- **Lombok**, **ModelMapper**, **PDFBox**
- **SpringDoc OpenAPI** (Swagger UI)
- **java-jwt (Auth0)** para autenticação JWT (access token + refresh token)
- **Maven** (wrapper `./mvnw` incluso)

### Frontend
- **Next.js 16** (App Router) + **React 19**
- JavaScript + CSS, **PrimeReact** + PrimeFlex/PrimeIcons
- **`@bernardo-dias/react-cloudsupport`** (providers, cliente de webservices) e `oidc-client-ts`
- **ESLint** (`eslint-config-next`)

### Banco de dados
- **Microsoft SQL Server** (local, porta `1433`)

---

## 🧩 Módulos

### Backend (`backend/src/main/java/erp/uniaura`)

Seguindo o padrão do manual da Cloudsupport, o código se organiza por camada e, dentro de cada uma, por módulo:

| Pacote | Conteúdo |
|---|---|
| `persistence/entities`, `persistence/converters` | entidades JPA (estendem `BaseEntity`) e conversores |
| `services/web` | `@Ws`: webservices consumidos pelo frontend |
| `services/common` | `@Service`: regras de negócio, um por funcionalidade |
| `services/jobs` | tarefas agendadas (ex.: biblioteca) |
| `infra` | segurança/JWT, CORS, OpenAPI, persistência, e-mail, armazenamento de arquivos, gerador de protocolos e seeder do admin |

Módulos (presentes em `services/*`): `autenticacao`, `auditoria`, `aluno`, `professor`, `funcionario`,
`responsavel`, `curso`, `disciplina`, `turma`, `matricula`, `preMatricula`, `nota`, `frequencia`,
`atividade`, `atividadeComplementar`, `material`, `calendario`, `coordenacao`, `acompanhamento`,
`academico`, `avaliacaoDocente`, `estagio`, `certificado`, `biblioteca`, `financeiro`, `documento`, `processo`,
`ouvidoria`, `comunicado`, `contato`, `notificacao`, `lgpd`, `relatorio`, `tcc`, `usuario`.

A migração para a arquitetura Cloudsupport está documentada em [`docs/migracao-cloudsupport.md`](docs/migracao-cloudsupport.md).
O login continua próprio (`TokenService`, JWT emitido pelo projeto) — exceção documentada ao manual,
que prevê um provedor OIDC externo; a validação do JWT é feita pela Cloudsupport.

### Perfis de usuário

`ADMIN`, `SECRETARIA`, `COORDENADOR`, `PROFESSOR`, `ALUNO`, `RESPONSAVEL`, `BIBLIOTECARIO`, `FINANCEIRO`.
Cada perfil tem sua própria área no frontend (ex.: `/secretaria/dashboard`, `/biblioteca/acervo`).

---

## 📁 Estrutura do projeto

```
UniAura/
├── backend/                               # API Spring Boot
│   ├── pom.xml
│   └── src/main/
│       ├── java/erp/uniaura/
│       │   ├── UniAuraApplication.java
│       │   ├── infra/                     # config, email, persistence, protocolo, security, seed, storage
│       │   ├── persistence/               # entities/, converters/
│       │   └── services/                  # web/ (@Ws), common/ (@Service), jobs/
│       └── resources/
│           ├── application.properties
│           ├── application-local.properties.example
│           ├── catalogo/cursos.json
│           └── db/changelog/              # master + changes/001..007 (Liquibase)
├── frontend/                              # Next.js (App Router)
│   ├── package.json
│   ├── next.config.mjs                    # basePath, redirects e proxy /api
│   ├── DESIGN-SYSTEM.md
│   ├── public/img/
│   └── src/
│       ├── app/
│       │   ├── web/                       # site institucional: cursos, alunos, a-universidade, notícias, contato...
│       │   ├── login/, recuperar-senha/, portal-do-aluno/
│       │   ├── admin/, secretaria/, coordenacao/, professor/,
│       │   │   responsavel/, biblioteca/, financeiro/
│       │   └── remotes/, sistemas/        # remotes da Cloudsupport e permissões
│       ├── components/                    # interno/ (AppShell, CRUD), providers/, web/, ui/
│       ├── screens/                       # telas do portal do aluno
│       ├── data/                          # conteúdo das páginas de cada curso
│       ├── hooks/
│       ├── lib/                           # cliente da API (api/), auth, máscaras, formatação, tema
│       └── styles/
├── docs/
│   └── migracao-cloudsupport.md
├── scripts/
│   └── setup-database.sql                 # cria banco + login (executar uma vez)
└── storage/                               # arquivos enviados (uploads locais, criado em runtime)
```

---

## 🛠️ Tecnologias

<div align="center">
    <img 
        alt="Java" 
        title="Java" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=java" 
    />
    <img 
        alt="Spring" 
        title="Spring" 
        width="40px" 
        style="padding: 5px;" 
        src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" 
    />
    <img 
        alt="JavaScript" 
        title="JavaScript" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=javascript" 
    />
    <img 
        alt="React" 
        title="React" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=react" 
    />
    <img 
        alt="Next.js" 
        title="Next.js" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=nextjs" 
    />
    <img 
        alt="HTML" 
        title="HTML" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=html" 
    />
    <img 
        alt="CSS" 
        title="CSS" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=css" 
    />
    <img 
        alt="SqlServer" 
        title="SqlServer" 
        width="40px" 
        style="padding: 5px;" 
        src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/microsoftsqlserver/microsoftsqlserver-original.svg" 
    />
    <img 
        alt="Git" 
        title="Git" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=git" 
    />
    <img 
        alt="GitHub" 
        title="GitHub" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=github" 
    />
    <img 
        alt="IntelliJ" 
        title="IntelliJ IDEA" 
        width="40px" 
        style="padding: 5px;" 
        src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/intellij/intellij-original.svg" 
    />
    <img 
        alt="VS Code" 
        title="VS Code" 
        width="40px" 
        style="padding: 5px;" 
        src="https://skillicons.dev/icons?i=vscode" 
    />
</div>

---

## ⚙️ Pré-requisitos

- **JDK 17**
- **Maven 3.9+** (ou o wrapper `./mvnw`)
- **Node.js 20.9+** e **npm** (exigido pelo Next.js 16)
- **SQL Server 2019+** rodando em `localhost:1433` (com autenticação SQL/mixed mode habilitada)
- **SSMS** (SQL Server Management Studio) para executar o script inicial

---

## 🚀 Setup

### 1. Clonar o repositório
```powershell
git clone https://github.com/devlucasaf/UniAura.git
cd UniAura
```

### 2. Banco de dados (SQL Server + SSMS)

O schema é criado pelo **Liquibase** na primeira subida do backend (changelog em `backend/src/main/resources/db/changelog`). Crie o banco `UniAuraErpDB` vazio; não rode scripts à mão.
Você só precisa criar o **banco, o login e as permissões** uma única vez.

1. Abra o **SSMS** e conecte-se à instância como administrador (ex.: login `sa`).
2. Abra o arquivo [`scripts/setup-database.sql`](scripts/setup-database.sql) (**File > Open > File...**).
3. Execute o script (**F5**). Ele cria o banco, o login SQL `erp_academic_user` e concede `db_owner`.
4. Garanta que a instância esteja em **"SQL Server and Windows Authentication mode"**
   (botão direito na instância > **Properties > Security**) e **reinicie o serviço** do SQL Server.

> ⚠️ Confira se o nome do banco no script bate com o `databaseName` da
> `spring.datasource.url` em `application.properties` (atualmente `UniAuraErpDB`).

### 3. Credenciais locais (perfil `local`)

Nenhuma senha fica no `application.properties` versionado. O perfil ativo padrão é `local`,
que carrega o arquivo `application-local.properties` (ignorado pelo Git):

```powershell
cd backend/src/main/resources
copy application-local.properties.example application-local.properties
```

Preencha nele:
- `spring.datasource.username` / `spring.datasource.password`
- `security.jwt.secret` (gere com `openssl rand -base64 48`)
- `spring.mail.username` / `spring.mail.password` (opcional)

Como alternativa, use variáveis de ambiente:

| Variável | Uso | Padrão |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | perfil ativo | `local` |
| `DB_USER` / `DB_PASS` | credenciais do SQL Server | — |
| `JWT_SECRET` | segredo de assinatura do JWT (mínimo de 32 caracteres; **sem valor padrão**, a aplicação não sobe sem ele) | — |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USER` / `MAIL_PASS` | SMTP | `smtp.gmail.com` / `587` |
| `STORAGE_TYPE` / `STORAGE_LOCAL_PATH` | armazenamento de uploads | `local` / `./storage` |
| `START_FRONTEND` | backend inicia o frontend junto (dev) | `true` |

### 4. Schema e usuário admin

Ao subir o Spring Boot:

- O **Liquibase** cria/atualiza o schema (o Hibernate apenas valida com `ddl-auto=validate`).
- O **`AdminSeeder`** cria o administrador inicial **só se o sistema ainda não tiver nenhum**. Não existe senha padrão:
  defina antes as variáveis de ambiente `UNIAURA_ADMIN_EMAIL` e `UNIAURA_ADMIN_SENHA` (mínimo de 12 caracteres), ou as
  chaves `uniaura.admin.email` e `uniaura.admin.senha` no `application-local.properties`. A senha nunca é registrada no log.
  Sem elas e sem nenhum administrador, a aplicação se recusa a subir.

> ⚠️ O banco muda só por migrations do Liquibase: para alterar uma tabela, crie um novo arquivo em
> `db/changelog/changes/` (ex.: `002-...sql`) e inclua no `db.changelog-master.xml`. Nunca edite um já executado.

### 5. Backend

```powershell
cd backend
./mvnw spring-boot:run
```

No IntelliJ, também há a run configuration **Backend** em `.run/`.

- API: **http://localhost:8080/api** (webservices em `/api/uniaura/<funcionalidade>.v1`)
- Swagger UI: **http://localhost:8080/api/swagger-ui.html**
- Arquivos enviados: servidos em **`/api/files`**

Com `START_FRONTEND=true` (padrão), o backend executa `npm run dev` na pasta `frontend/` e abre o
navegador. Defina `START_FRONTEND=false` para rodar o frontend separadamente.

### 6. Frontend

#### Pacote privado da cloudsupport

O frontend depende de `@bernardo-dias/react-cloudsupport`, que **não é público**: ele fica num registro
privado do GitLab e o acesso é concedido pelo Bernardo (dono da arquitetura). O `frontend/.npmrc` está no
`.gitignore` de propósito: ele é uma configuração local, **nunca** faça commit dele nem de credenciais.

Escolha uma das opções:

**A) Pelo registro do GitLab, com o seu token pessoal**
1. Peça acesso ao Bernardo e gere um token com permissão de leitura de pacotes (`read_api`/`read_package_registry`).
2. Configure o registro e o token no `.npmrc` do **seu usuário**, fora do repositório:
   ```powershell
   npm config set @bernardo-dias:registry https://gitlab.com/api/v4/projects/46082054/packages/npm/
   npm config set //gitlab.com/api/v4/projects/46082054/packages/npm/:_authToken SEU_TOKEN
   ```

**B) Pelo clone local da arquitetura (sem token)**
1. No clone da cloudsupport-react, gere o pacote: `npm pack` (rode o build do clone antes, se ele exigir).
2. No `frontend`, instale o arquivo gerado sem alterar o `package.json`:
   ```powershell
   npm install --no-save C:\caminho\do\clone\bernardo-dias-react-cloudsupport-1.7.0.tgz
   ```

#### Instalar e rodar

```powershell
cd frontend
npm install
npm run dev
```

App disponível em: **http://localhost:3000/uniaura/app**

O `next.config.mjs` define o `basePath` `/uniaura/app` e redireciona `/api/*` para
`http://localhost:8080/api/*`, então o frontend não precisa de configuração de CORS em dev.

Outros scripts: `npm run build`, `npm run start`, `npm run lint`.

---

## 📜 Licença

Distribuído sob a licença MIT. Veja `LICENSE` para mais informações.

<img
    width="100%"
    src="https://capsule-render.vercel.app/api?type=waving&color=A020F0&height=120&section=footer"
/>