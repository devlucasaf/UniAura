package erp.uniaura.suporte;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.Curso;
import erp.uniaura.persistence.entities.DiaSemana;
import erp.uniaura.persistence.entities.Disciplina;
import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.Livro;
import erp.uniaura.persistence.entities.NivelCurso;
import erp.uniaura.persistence.entities.PedidoRecuperacaoSenha;
import erp.uniaura.persistence.entities.Professor;
import erp.uniaura.persistence.entities.StatusAluno;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusMatricula;
import erp.uniaura.persistence.entities.StatusMensalidade;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Turma;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.persistence.entities.Turno;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.usuario.CriarUsuarioComponent;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class CriadorDeCenario {

    public static final String SENHA = "Senha@12345";

    public record UsuarioCriado(Long uid, String email) {
    }

    public record AlunoCriado(Long alunoUid, Long usuarioUid, String email) {
    }

    public record ProfessorCriado(Long professorUid, Long usuarioUid, String email) {
    }

    public record TurmaCriada(Long turmaUid, Long turmaDisciplinaUid, String periodoLetivo) {
    }

    @Autowired
    private CriarUsuarioComponent criarUsuarioComponent;

    @Autowired
    private TransactionTemplate transacao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager em;

    // --- CRIA UM USUÁRIO ATIVO DO PERFIL PEDIDO, COM A SENHA PADRÃO DOS TESTES ---
    public UsuarioCriado criarUsuario(TipoUsuario perfil) {
        String email = perfil.name().toLowerCase() + "-" + UUID.randomUUID() + "@teste.uniaura.edu.br";
        Usuario usuario = criarUsuarioComponent.criar("Teste " + perfil.name(), email,
                SENHA, null, null, null, true, perfil);

        return new UsuarioCriado(usuario.getUid(), email);
    }

    // --- CRIA UM USUÁRIO COM CPF E NASCIMENTO, QUE A RECUPERAÇÃO DE SENHA EXIGE ---
    public UsuarioCriado criarUsuarioComIdentidade(TipoUsuario perfil, String cpf, LocalDate nascimento, boolean ativo) {
        liberarCpf(cpf);

        String email = perfil.name().toLowerCase() + "-" + UUID.randomUUID() + "@teste.uniaura.edu.br";
        Usuario usuario = criarUsuarioComponent.criar("Teste " + perfil.name(), email,
                SENHA, cpf, null, nascimento, ativo, perfil);

        return new UsuarioCriado(usuario.getUid(), email);
    }

    // --- CRIA UM PEDIDO DE RECUPERAÇÃO COM UM CÓDIGO CONHECIDO, JÁ QUE O CÓDIGO REAL SÓ EXISTE NO E-MAIL ---
    public void criarPedidoDeRecuperacao(Long usuarioUid, String codigo, OffsetDateTime expiraEm) {
        transacao.executeWithoutResult(status -> {
            PedidoRecuperacaoSenha pedido = new PedidoRecuperacaoSenha();

            pedido.setUsuario(usuarioPorUid(usuarioUid));
            pedido.setCodigoHash(passwordEncoder.encode(codigo));
            pedido.setSolicitadoEm(OffsetDateTime.now());
            pedido.setExpiraEm(expiraEm);
            pedido.setTentativas(0);
            pedido.persist();
        });
    }

    // --- BUSCA UM USUÁRIO PELO UID DIRETO NO BANCO ---
    private Usuario usuarioPorUid(Long uid) {
        return em.createQuery("select u from Usuario u where u.uid = :uid", Usuario.class)
                .setParameter("uid", uid)
                .getSingleResult();
    }

    // --- CRIA O USUÁRIO ALUNO JUNTO COM O CADASTRO DE ALUNO ---
    public AlunoCriado criarAluno() {
        UsuarioCriado usuarioCriado = criarUsuario(TipoUsuario.ALUNO);

        return transacao.execute(status -> {
            Aluno aluno = new Aluno();

            aluno.setUsuario(usuarioPorUid(usuarioCriado.uid()));
            aluno.setMatriculaRA(String.valueOf(10_000_000 + (int) (Math.random() * 89_999_999)));
            aluno.setDataIngresso(LocalDate.now());
            aluno.setStatus(StatusAluno.ATIVO);
            aluno.setPublicoAlvoEducacaoEspecial(false);
            aluno.setCanhoto(false);
            aluno.setNecessitaAcompanhamentoInstitucional(false);
            aluno.persist();

            return new AlunoCriado(aluno.getUid(), usuarioCriado.uid(), usuarioCriado.email());
        });
    }

    // --- CRIA O USUÁRIO PROFESSOR JUNTO COM O CADASTRO DE PROFESSOR ---
    public ProfessorCriado criarProfessor() {
        UsuarioCriado usuarioCriado = criarUsuario(TipoUsuario.PROFESSOR);

        return transacao.execute(status -> {
            Professor professor = new Professor();

            professor.setUsuario(usuarioPorUid(usuarioCriado.uid()));
            professor.setDataAdmissao(LocalDate.now().minusYears(2));
            professor.setAtivo(true);
            professor.persist();

            return new ProfessorCriado(professor.getUid(), usuarioCriado.uid(), usuarioCriado.email());
        });
    }

    // --- CRIA CURSO, TURMA E UMA DISCIPLINA NA TURMA, LECIONADA PELO PROFESSOR INFORMADO ---
    public TurmaCriada criarTurmaComDisciplina(ProfessorCriado lecionadoPor, int capacidade, boolean ativa) {
        String sufixo = UUID.randomUUID().toString().replace("-", "");
        String periodoLetivo = "2099/" + sufixo.substring(0, 6);

        return transacao.execute(status -> {
            Curso curso = new Curso();

            curso.setNome("Curso de teste " + sufixo);
            curso.setNivel(NivelCurso.SUPERIOR);
            curso.setDuracaoSemestres(8);
            curso.setCargaHorariaTotal(3200);
            curso.setAtivo(true);
            curso.persist();

            Turma turma = new Turma();

            turma.setCodigo("T-" + sufixo);
            turma.setCurso(curso);
            turma.setPeriodoLetivo(periodoLetivo);
            turma.setSerie("1º semestre");
            turma.setTurno(Turno.NOITE);
            turma.setCapacidadeMaxima(capacidade);
            turma.setAtiva(ativa);
            turma.persist();

            Disciplina disciplina = new Disciplina();

            disciplina.setCodigo("D" + sufixo.substring(0, 15));
            disciplina.setNome("Disciplina de teste");
            disciplina.setCargaHoraria(60);
            disciplina.setCurso(curso);
            disciplina.setPeriodo(1);
            disciplina.setAtivo(true);
            disciplina.persist();

            Professor professor = em.createQuery("select p from Professor p where p.uid = :uid", Professor.class)
                    .setParameter("uid", lecionadoPor.professorUid())
                    .getSingleResult();

            TurmaDisciplina turmaDisciplina = new TurmaDisciplina();

            turmaDisciplina.setTurma(turma);
            turmaDisciplina.setDisciplina(disciplina);
            turmaDisciplina.setProfessor(professor);
            turmaDisciplina.setDiaSemana(DiaSemana.SEGUNDA);
            turmaDisciplina.setHorarioInicio(LocalTime.of(19, 0));
            turmaDisciplina.setHorarioFim(LocalTime.of(20, 40));
            turmaDisciplina.persist();

            return new TurmaCriada(turma.getUid(), turmaDisciplina.getUid(), periodoLetivo);
        });
    }

    // --- CRIA UM LIVRO COM UM EXEMPLAR DISPONÍVEL ---
    public Long criarExemplarDisponivel() {
        return transacao.execute(status -> {
            Livro livro = new Livro();

            livro.setTitulo("Livro de teste " + UUID.randomUUID());
            livro.setAutor("Autor de teste");
            livro.persist();

            Exemplar exemplar = new Exemplar();

            exemplar.setLivro(livro);
            exemplar.setCodigoBarras("T" + UUID.randomUUID().toString().replace("-", "").substring(0, 20));
            exemplar.setStatus(StatusExemplar.DISPONIVEL);
            exemplar.persist();

            return exemplar.getUid();
        });
    }

    // --- RECUA O PRAZO DE DEVOLUÇÃO PARA SIMULAR UM EMPRÉSTIMO ATRASADO SEM ESPERAR DIAS ---
    public void atrasarEmprestimo(Long emprestimoUid, int dias) {
        transacao.executeWithoutResult(status -> em
                .createQuery("update Emprestimo e set e.dataDevolucaoPrevista = :previsto where e.uid = :uid")
                .setParameter("previsto", LocalDateTime.now().minusDays(dias))
                .setParameter("uid", emprestimoUid)
                .executeUpdate());
    }

    // --- CONSULTA UM VALOR NO BANCO, PARA O TESTE CONFERIR O QUE FICOU GRAVADO ---
    public <T> T consultar(String jpql, Class<T> tipo, Object... parametros) {
        return transacao.execute(status -> {
            var consulta = em.createQuery(jpql, tipo);

            for (int i = 0; i < parametros.length; i++) {
                consulta.setParameter(i + 1, parametros[i]);
            }

            return consulta.getSingleResult();
        });
    }

    // --- DESATIVA O USUÁRIO DIRETO NO BANCO ---
    public void desativarUsuario(Long usuarioUid) {
        transacao.executeWithoutResult(status -> em
                .createQuery("update Usuario u set u.ativo = false where u.uid = :uid")
                .setParameter("uid", usuarioUid)
                .executeUpdate());
    }

    // --- GRAVA CPF, TELEFONE E NASCIMENTO DO USUÁRIO DIRETO NO BANCO, PARA PROVAR QUE FICAM OCULTOS ---
    public void definirDadosPessoais(Long usuarioUid, String cpf, String telefone, LocalDate nascimento) {
        liberarCpf(cpf);

        transacao.executeWithoutResult(status -> em
                .createQuery("update Usuario u set u.cpf = :cpf, u.telefone = :telefone, u.dataNascimento = :nascimento where u.uid = :uid")
                .setParameter("cpf", cpf)
                .setParameter("telefone", telefone)
                .setParameter("nascimento", nascimento)
                .setParameter("uid", usuarioUid)
                .executeUpdate());
    }

    // --- O CPF É ÚNICO NO BANCO (ÍNDICE uxUsuarioCpf); OS TESTES REUSAM CPFS FIXOS, ENTÃO QUEM O TINHA ANTES (DE OUTRO TESTE) PERDE O CPF ---
    public void liberarCpf(String cpf) {
        if (cpf == null) {
            return;
        }

        transacao.executeWithoutResult(status -> em
                .createQuery("update Usuario u set u.cpf = null where u.cpf = :cpf")
                .setParameter("cpf", cpf)
                .executeUpdate());
    }

    // --- DEFINE O STATUS DA MENSALIDADE DIRETO NO BANCO: A API NÃO DEIXA MAIS ESCOLHER O STATUS NO CADASTRO, SÓ PAGAMENTO, CANCELAMENTO E JOB MUDAM ---
    public void definirStatusDaMensalidade(Long mensalidadeUid, StatusMensalidade status) {
        transacao.executeWithoutResult(st -> em
                .createQuery("update Mensalidade m set m.status = :status where m.uid = :uid")
                .setParameter("status", status)
                .setParameter("uid", mensalidadeUid)
                .executeUpdate());
    }

    // --- CANCELA TODAS AS MATRÍCULAS DO ALUNO DIRETO NO BANCO ---
    public void cancelarMatriculas(Long alunoUid) {
        transacao.executeWithoutResult(status -> em
                .createQuery("update Matricula m set m.status = :status where m.aluno.uid = :uid")
                .setParameter("status", StatusMatricula.CANCELADA)
                .setParameter("uid", alunoUid)
                .executeUpdate());
    }

    // --- APAGA O USUÁRIO DIRETO NO BANCO ---
    public void apagarUsuario(Long usuarioUid) {
        transacao.executeWithoutResult(status -> em
                .createQuery("delete from Usuario u where u.uid = :uid")
                .setParameter("uid", usuarioUid)
                .executeUpdate());
    }

    // --- TROCA O TOKEN DA CONFIRMAÇÃO PENDENTE POR UM CONHECIDO ---
    public void substituirConfirmacaoDeCadastro(String emailDoUsuario, String novoHash, OffsetDateTime expiraEm) {
        transacao.executeWithoutResult(status -> em
                .createQuery("update ConfirmacaoDeCadastro c set c.tokenHash = :hash, c.expiraEm = :expira, c.consumidoEm = null "
                        + "where c.consumidoEm is null and c.usuario.id = (select u.id from Usuario u where u.email = :email)")
                .setParameter("hash", novoHash)
                .setParameter("expira", expiraEm)
                .setParameter("email", emailDoUsuario)
                .executeUpdate());
    }

    // --- APAGA OS REGISTROS DO LIMITE DE REQUISIÇÕES CUJA CHAVE CASA COM O PADRÃO ---
    public void limparRegistrosDeRequisicao(String padraoDaChave) {
        transacao.executeWithoutResult(status -> em
                .createQuery("delete from RegistroDeRequisicao r where r.chave like :padrao")
                .setParameter("padrao", padraoDaChave)
                .executeUpdate());
    }
}
