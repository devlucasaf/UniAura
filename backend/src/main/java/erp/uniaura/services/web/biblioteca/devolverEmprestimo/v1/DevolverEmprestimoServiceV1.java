package erp.uniaura.services.web.biblioteca.devolverEmprestimo.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Emprestimo;
import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.Multa;
import erp.uniaura.persistence.entities.Reserva;
import erp.uniaura.persistence.entities.StatusEmprestimo;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusMulta;
import erp.uniaura.persistence.entities.StatusReserva;
import erp.uniaura.services.common.biblioteca.BuscarEmprestimoComponent;
import erp.uniaura.services.common.biblioteca.CalcularDiasDeAtrasoComponent;
import erp.uniaura.services.common.biblioteca.ObterConfiguracaoDaBibliotecaComponent;
import erp.uniaura.services.common.biblioteca.DestinarExemplarNaFilaComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DevolverEmprestimoServiceV1 extends BaseService {

    private final DestinarExemplarNaFilaComponent destinarExemplarNaFilaComponent;
    private final BuscarEmprestimoComponent buscarEmprestimoComponent;
    private final CalcularDiasDeAtrasoComponent calcularDiasDeAtrasoComponent;
    private final ObterConfiguracaoDaBibliotecaComponent obterConfiguracaoDaBibliotecaComponent;

    // --- REGISTRA A DEVOLUÇÃO, GERA MULTA SE HOUVER ATRASO E LIBERA O EXEMPLAR ---
    @Transactional
    public void devolver(DevolverEmprestimoParamsV1 params) {
        Emprestimo emprestimo = buscarEmprestimoComponent.buscarPorUid(params.getUid());

        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new BusinessException("Este empréstimo já foi devolvido.");
        }

        LocalDateTime agora = LocalDateTime.now();

        emprestimo.setDataDevolucaoEfetiva(agora);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.merge();

        int diasAtraso = calcularDiasDeAtrasoComponent.calcular(emprestimo.getDataDevolucaoPrevista(), agora);

        if (diasAtraso > 0) {
            gerarMulta(emprestimo, diasAtraso);
        }

        destinarExemplarNaFilaComponent.destinar(emprestimo.getExemplar(), agora);
    }

    // --- O ATRASO VIRA MULTA PENDENTE ---
    private void gerarMulta(Emprestimo emprestimo, int diasAtraso) {
        BigDecimal valorPorDia = obterConfiguracaoDaBibliotecaComponent.obter().getValorMultaDia();

        Multa multa = new Multa();

        multa.setEmprestimo(emprestimo);
        multa.setValor(valorPorDia.multiply(BigDecimal.valueOf(diasAtraso)));
        multa.setDiasAtraso(diasAtraso);
        multa.setStatus(StatusMulta.PENDENTE);
        multa.persist();
    }
}
