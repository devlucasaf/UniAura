package erp.uniaura.services.common.seguranca;

import cloudsupport.services.BaseComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class LimitarRequisicoesComponent extends BaseComponent {

    private final ObterIpDoClienteComponent obterIpDoClienteComponent;
    private final RegistrarRequisicaoComponent registrarRequisicaoComponent;

    // --- DESLIGUE EM AMBIENTE LOCAL COM uniaura.limite-requisicoes.ativo=false ---
    @Value("${uniaura.limite-requisicoes.ativo:true}")
    private boolean ativo;

    // --- NO MÁXIMO CHAMADAS DA FUNCIONALIDADE POR IP DENTRO DA JANELA ---
    public void limitarPorIp(String funcionalidade, int maximo, Duration janela) {
        if (!ativo) {
            return;
        }

        registrarRequisicaoComponent.registrarTransacaoPropriaRequisicao(funcionalidade + "|ip|" + obterIpDoClienteComponent.obterIPRequisicao(), maximo, janela);
    }

    // --- O MESMO LIMITE, MAS POR UM ALVO, QUE VALE MESMO QUANDO O IP MUDA ---
    public void limitarPorAlvo(String funcionalidade, String alvo, int maximo, Duration janela) {
        if (!ativo) {
            return;
        }

        String chave = funcionalidade + "|alvo|" + alvo.trim().toUpperCase();

        if (chave.length() > 150) {
            chave = chave.substring(0, 150);
        }

        registrarRequisicaoComponent.registrarTransacaoPropriaRequisicao(chave, maximo, janela);
    }
}
