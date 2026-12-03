package erp.uniaura.services.web.biblioteca.registrarEmprestimo.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Emprestimo;
import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.Reserva;
import erp.uniaura.persistence.entities.StatusEmprestimo;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusReserva;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.biblioteca.BuscarExemplarComponent;
import erp.uniaura.services.common.biblioteca.CalcularPrazoDoEmprestimoComponent;
import erp.uniaura.services.common.biblioteca.ObterConfiguracaoDaBibliotecaComponent;
import erp.uniaura.services.common.biblioteca.ParametrosDaBiblioteca;
import erp.uniaura.services.common.biblioteca.ReordenarFilaDeReservasComponent;
import erp.uniaura.services.common.biblioteca.VerificarMultaPendenteDoUsuarioComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.concorrencia.ObterLockExclusivoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrarEmprestimoServiceV1 extends BaseService {

    private final ObterLockExclusivoComponent obterLockExclusivoComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final BuscarExemplarComponent buscarExemplarComponent;
    private final ObterConfiguracaoDaBibliotecaComponent obterConfiguracaoDaBibliotecaComponent;
    private final VerificarMultaPendenteDoUsuarioComponent verificarMultaPendenteDoUsuarioComponent;
    private final CalcularPrazoDoEmprestimoComponent calcularPrazoDoEmprestimoComponent;
    private final ReordenarFilaDeReservasComponent reordenarFilaDeReservasComponent;

    // --- REGISTRA O EMPRÉSTIMO APÓS VALIDAR DISPONIBILIDADE, MULTA E LIMITE ---
    @Transactional
    public RegistrarEmprestimoRetornoV1 registrar(Long atendenteUid, RegistrarEmprestimoParamsV1 params) {
        ParametrosDaBiblioteca configuracao = obterConfiguracaoDaBibliotecaComponent.obter();

        Exemplar exemplar = buscarExemplar(params);
        Usuario usuario = buscarUsuarioComponent.buscarPorUid(params.getUsuarioUid());

        // --- O EXEMPLAR PODE VIR PELO UID OU PELO CÓDIGO DE BARRAS; A CHAVE É SEMPRE O UID DELE, PARA AS DUAS FORMAS SE ENFILEIRAREM ---
        // DEPOIS DO LOCK O EXEMPLAR É RELIDO DO BANCO: O STATUS CARREGADO ACIMA PODE SER O ANTERIOR AO EMPRÉSTIMO QUE ACABOU DE TERMINAR.
        obterLockExclusivoComponent.obter("uniaura:emprestimo:exemplar:" + exemplar.getUid());
        obterLockExclusivoComponent.obter("uniaura:emprestimo:usuario:" + usuario.getUid());

        em().refresh(exemplar);

        // --- O EXEMPLAR RESERVADO SÓ SAI PARA QUEM TEM A RESERVA COM EXEMPLAR À ESPERA; ANTES, NINGUÉM CONSEGUIA RETIRÁ-LO ---
        if (exemplar.getStatus() == StatusExemplar.RESERVADO) {
            if (buscarReservaComExemplarDoUsuario(exemplar, usuario) == null) {
                throw new BusinessException("Este exemplar está reservado para outro usuário.");
            }
        } else if (exemplar.getStatus() != StatusExemplar.DISPONIVEL) {
            throw new BusinessException("Exemplar não está disponível para empréstimo. Status atual: " + exemplar.getStatus());
        }

        if (verificarMultaPendenteDoUsuarioComponent.existe(usuario)) {
            throw new BusinessException("Usuário possui multa pendente e não pode realizar novos empréstimos.");
        }

        Long ativos = em()
                .createQuery("select count(e) from Emprestimo e where e.usuario = :usuario and e.status in :status", Long.class)
                .setParameter("usuario", usuario)
                .setParameter("status", List.of(StatusEmprestimo.ATIVO, StatusEmprestimo.ATRASADO))
                .getSingleResult();

        if (ativos >= configuracao.getMaximosEmprestimosSimultaneos()) {
            throw new BusinessException("Limite de empréstimos simultâneos atingido (" + configuracao.getMaximosEmprestimosSimultaneos() + ").");
        }

        LocalDateTime agora = LocalDateTime.now();

        Emprestimo emprestimo = new Emprestimo();

        emprestimo.setExemplar(exemplar);
        emprestimo.setUsuario(usuario);
        emprestimo.setDataEmprestimo(agora);
        emprestimo.setDataDevolucaoPrevista(agora.plusDays(calcularPrazoDoEmprestimoComponent.calcular(usuario)));
        emprestimo.setRenovacoes(0);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        emprestimo.setCriadoPor(buscarUsuarioComponent.buscarAutenticadoPorUid(atendenteUid));
        emprestimo.persist();

        exemplar.setStatus(StatusExemplar.EMPRESTADO);
        exemplar.merge();

        atenderReservaDoUsuario(exemplar, usuario);

        RegistrarEmprestimoRetornoV1 retorno = new RegistrarEmprestimoRetornoV1();

        retorno.setUid(emprestimo.getUid());
        retorno.setDataDevolucaoPrevista(emprestimo.getDataDevolucaoPrevista());

        return retorno;
    }

    // --- O EXEMPLAR VEM PELO UID OU, NO BALCÃO, PELO CÓDIGO DE BARRAS LIDO ---
    private Exemplar buscarExemplar(RegistrarEmprestimoParamsV1 params) {
        if (params.getExemplarUid() != null) {
            return buscarExemplarComponent.buscarPorUid(params.getExemplarUid());
        }

        if (params.getCodigoBarras() != null && !params.getCodigoBarras().isBlank()) {
            return buscarExemplarComponent.buscarPorCodigoDeBarras(params.getCodigoBarras());
        }

        throw new BusinessException("Informe o uid do exemplar ou o código de barras.");
    }

    // --- A RESERVA QUE O USUÁRIO TEM PARA ESTE LIVRO E QUE JÁ RECEBEU UM EXEMPLAR (prazoRetirada PREENCHIDO); NULL SE NÃO HOUVER ---
    private Reserva buscarReservaComExemplarDoUsuario(Exemplar exemplar, Usuario usuario) {
        List<Reserva> encontradas = em()
                .createQuery("select r from Reserva r where r.livro = :livro and r.usuario = :usuario and r.status = :status and r.prazoRetirada is not null", Reserva.class)
                .setParameter("livro", exemplar.getLivro())
                .setParameter("usuario", usuario)
                .setParameter("status", StatusReserva.AGUARDANDO)
                .setMaxResults(1)
                .getResultList();

        if (encontradas.isEmpty()) {
            return null;
        }

        return encontradas.get(0);
    }

    // --- QUEM RETIRA O EXEMPLAR TEM A SUA RESERVA DESTE LIVRO MARCADA COMO ATENDIDA, ESTEJA ONDE ESTIVER NA FILA ---
    private void atenderReservaDoUsuario(Exemplar exemplar, Usuario usuario) {
        List<Reserva> daFila = em()
                .createQuery("select r from Reserva r where r.livro = :livro and r.usuario = :usuario and r.status = :status order by r.posicaoFila", Reserva.class)
                .setParameter("livro", exemplar.getLivro())
                .setParameter("usuario", usuario)
                .setParameter("status", StatusReserva.AGUARDANDO)
                .setMaxResults(1)
                .getResultList();

        if (daFila.isEmpty()) {
            return;
        }

        Reserva reserva = daFila.get(0);

        reserva.setStatus(StatusReserva.ATENDIDA);
        reserva.merge();

        reordenarFilaDeReservasComponent.reordenar(exemplar.getLivro());
    }
}
