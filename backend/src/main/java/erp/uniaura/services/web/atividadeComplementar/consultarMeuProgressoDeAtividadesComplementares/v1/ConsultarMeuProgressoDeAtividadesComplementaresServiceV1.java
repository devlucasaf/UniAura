package erp.uniaura.services.web.atividadeComplementar.consultarMeuProgressoDeAtividadesComplementares.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.CategoriaAtividadeComplementar;
import erp.uniaura.persistence.entities.StatusAtividadeComplementar;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultarMeuProgressoDeAtividadesComplementaresServiceV1 extends BaseService {

    private static final int HORAS_EXIGIDAS = 140;

    private final BuscarAlunoComponent buscarAlunoComponent;

    // --- SOMA AS HORAS DO ALUNO POR CATEGORIA E STATUS E CALCULA QUANTO FALTA ---
    @Transactional(readOnly = true)
    public ConsultarMeuProgressoDeAtividadesComplementaresRetornoV1 consultar(Long usuarioUid) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioUid(usuarioUid);

        List<Object[]> somas = em()
                .createQuery("select a.categoria, a.status, sum(a.horas) from AtividadeComplementar a where a.aluno = :aluno group by a.categoria, a.status", Object[].class)
                .setParameter("aluno", aluno)
                .getResultList();

        int totalAprovadas = 0;
        int totalPendentes = 0;
        List<ConsultarMeuProgressoDeAtividadesComplementaresCategoriaRetornoV1> porCategoria = new ArrayList<>();

        for (CategoriaAtividadeComplementar categoria : CategoriaAtividadeComplementar.values()) {
            int aprovadas = 0;
            int pendentes = 0;

            for (Object[] linha : somas) {
                if (linha[0] != categoria) {
                    continue;
                }

                int horas = ((Number) linha[2]).intValue();

                if (linha[1] == StatusAtividadeComplementar.APROVADA) {
                    aprovadas = aprovadas + horas;
                }

                if (linha[1] == StatusAtividadeComplementar.PENDENTE) {
                    pendentes = pendentes + horas;
                }
            }

            totalAprovadas = totalAprovadas + aprovadas;
            totalPendentes = totalPendentes + pendentes;

            ConsultarMeuProgressoDeAtividadesComplementaresCategoriaRetornoV1 item = new ConsultarMeuProgressoDeAtividadesComplementaresCategoriaRetornoV1();

            item.setCategoria(categoria);
            item.setHorasAprovadas(aprovadas);
            item.setHorasPendentes(pendentes);
            porCategoria.add(item);
        }

        int consideradas = Math.min(totalAprovadas, HORAS_EXIGIDAS);

        ConsultarMeuProgressoDeAtividadesComplementaresRetornoV1 retorno = new ConsultarMeuProgressoDeAtividadesComplementaresRetornoV1();

        retorno.setHorasExigidas(HORAS_EXIGIDAS);
        retorno.setHorasAprovadas(totalAprovadas);
        retorno.setHorasConsideradas(consideradas);
        retorno.setHorasPendentes(totalPendentes);
        retorno.setHorasFaltantes(HORAS_EXIGIDAS - consideradas);
        retorno.setPercentual(Math.round(consideradas * 100f / HORAS_EXIGIDAS));
        retorno.setPorCategoria(porCategoria);

        return retorno;
    }
}
