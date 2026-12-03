package erp.uniaura.services.web.estagio.analisarRelatorioDeEstagio.v1;

import cloudsupport.services.BaseService;
import erp.uniaura.services.common.estagio.VerificarAcessoAoEstagioComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Estagio;
import erp.uniaura.persistence.entities.RelatorioEstagio;
import erp.uniaura.persistence.entities.StatusRelatorioEstagio;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.concorrencia.ObterLockExclusivoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AnalisarRelatorioDeEstagioServiceV1 extends BaseService {

    private final ObterLockExclusivoComponent obterLockExclusivoComponent;
    private final VerificarAcessoAoEstagioComponent verificarAcessoAoEstagioComponent;

    private final BuscarUsuarioComponent buscarUsuarioComponent;

    // --- ANALISA O RELATÓRIO E, SE APROVADO, SOMA AS HORAS AO ESTÁGIO ---
    @Transactional
    public void analisar(Long usuarioUid, AnalisarRelatorioDeEstagioParamsV1 params) {
        // --- DUAS APROVAÇÕES AO MESMO TEMPO LERIAM "PENDENTE" AS DUAS E SOMARIAM AS HORAS DO ESTÁGIO DUAS VEZES; ALÉM DO RELATÓRIO, O ESTÁGIO TAMBÉM É TRAVADO ---
        obterLockExclusivoComponent.obter("uniaura:relatorio-estagio:" + params.getRelatorioUid());

        RelatorioEstagio relatorio = findByUid(RelatorioEstagio.class, params.getRelatorioUid())
                .orElseThrow(() -> new BusinessException("Relatório de estágio não encontrado."));

        em().refresh(relatorio);

        // --- O PROFESSOR SÓ ANALISA RELATÓRIOS DOS ESTÁGIOS QUE ORIENTA ---
        verificarAcessoAoEstagioComponent.validar(relatorio.getEstagio(), buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid));

        if (params.getStatus() == StatusRelatorioEstagio.PENDENTE) {
            throw new BusinessException("O resultado da análise deve ser APROVADO ou REJEITADO.");
        }

        if (relatorio.getStatus() != StatusRelatorioEstagio.PENDENTE) {
            throw new BusinessException("Este relatório já foi analisado.");
        }

        relatorio.setStatus(params.getStatus());
        relatorio.setObservacoes(params.getObservacoes());
        relatorio.setAnalisadoPor(buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid));
        relatorio.setAnalisadoEm(LocalDateTime.now());
        relatorio.merge();

        if (params.getStatus() == StatusRelatorioEstagio.APROVADO) {
            Estagio estagio = relatorio.getEstagio();

            estagio.setCargaHorariaCumprida(estagio.getCargaHorariaCumprida() + relatorio.getHorasRegistradas());
            estagio.merge();
        }
    }
}
