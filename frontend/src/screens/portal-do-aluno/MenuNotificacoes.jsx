"use client";

import { useCallback, useEffect, useRef, useState }     from "react";
import { useRouter }                                    from "next/navigation";
import { Button }                                       from "primereact/button";
import { OverlayPanel }                                 from "primereact/overlaypanel";
import { Badge }                                        from "primereact/badge";
import { pesquisarMinhasNotificacoes }                  from "@/app/remotes/uniaura/notificacao/pesquisarMinhasNotificacoesRemote";
import { marcarNotificacaoComoLida }                    from "@/app/remotes/uniaura/notificacao/marcarNotificacaoComoLidaRemote";
import { marcarTodasAsNotificacoesComoLidas }           from "@/app/remotes/uniaura/notificacao/marcarTodasAsNotificacoesComoLidasRemote";

const ICONES = {
    GERAL: "pi pi-megaphone",
    BIBLIOTECA: "pi pi-book",
    FINANCEIRO: "pi pi-wallet",
    ACADEMICO: "pi pi-chart-bar",
    OUVIDORIA: "pi pi-comment"
};

const INTERVALO_DE_ATUALIZACAO_EM_MS = 60000;

// --- "há 5 min", "há 3 h", "há 2 dias" ---
const haQuantoTempo = (texto) => {
    const minutos = Math.max(0, Math.round((Date.now() - new Date(texto).getTime()) / 60000));

    if (minutos < 1) {
        return "agora";
    }

    if (minutos < 60) {
        return `há ${minutos} min`;
    }

    const horas = Math.round(minutos / 60);

    if (horas < 24) {
        return `há ${horas} h`;
    }

    const dias = Math.round(horas / 24);

    return `há ${dias} ${dias === 1 ? "dia" : "dias"}`;
};

// --- SININHO DO CABEÇALHO, COM AS NOTIFICAÇÕES REAIS DO USUÁRIO LOGADO ---
export default function MenuNotificacoes() {
    const router = useRouter();
    const painelReferencia = useRef(null);
    const [notificacoes, setNotificacoes] = useState([]);
    const [naoLidas,     setNaoLidas]     = useState(0);

    const carregar = useCallback(async () => {
        try {
            const dados = await pesquisarMinhasNotificacoes({ de: 0, qtd: 20 });

            setNotificacoes(dados.lista);
            setNaoLidas(dados.naoLidas);
        } catch {
            // --- O SINO NÃO PODE DERRUBAR A TELA; NA FALHA, FICA COM O QUE JÁ TINHA ---
        }
    }, []);

    useEffect(() => {
        carregar();

        const intervalo = setInterval(carregar, INTERVALO_DE_ATUALIZACAO_EM_MS);

        return () => clearInterval(intervalo);
    }, [carregar]);

    const abrir = async (notificacao) => {
        if (!notificacao.lida) {
            try {
                await marcarNotificacaoComoLida({ uid: notificacao.uid });
            } catch {
                // --- SE NÃO MARCOU, A PRÓXIMA ATUALIZAÇÃO MOSTRA O ESTADO REAL ---
            }
            await carregar();
        }

        if (notificacao.link) {
            painelReferencia.current?.hide();
            router.push(notificacao.link);
        }
    };

    const marcarTodas = async () => {
        try {
            await marcarTodasAsNotificacoesComoLidas();
        } catch {
            // --- IDEM ---
        }
        await carregar();
    };

    return (
        <>
            <span className="ua-sino">
                <Button
                    icon="pi pi-bell"
                    rounded
                    text
                    className="ua-botao-topo"
                    aria-label={`Notificações${naoLidas ? `, ${naoLidas} não lidas` : ""}`}
                    tooltip="Notificações"
                    tooltipOptions={{ position: "bottom" }}
                    onClick={(evento) => painelReferencia.current?.toggle(evento)}
                />
                {naoLidas > 0 && <Badge value={naoLidas} severity="danger" className="ua-sino__contador" />}
            </span>

            <OverlayPanel ref={painelReferencia} className="ua-painel-flutuante" aria-label="Notificações">
                <div className="ua-notificacoes">
                    <div className="ua-notificacoes__cabecalho">
                        <strong>Notificações</strong>
                        <Button
                            type="button"
                            label="Marcar todas como lidas"
                            size="small"
                            text
                            disabled={naoLidas === 0}
                            onClick={marcarTodas}
                        />
                    </div>

                    {notificacoes.length === 0 && <p className="muted">Você não tem notificações.</p>}

                    <ul>
                        {notificacoes.map((notificacao) => (
                            <li key={notificacao.uid} className={notificacao.lida ? "lida" : undefined}>
                                <button type="button" onClick={() => abrir(notificacao)}>
                                    <i className={ICONES[notificacao.tipo] ?? ICONES.GERAL} aria-hidden="true" />
                                    <span>
                                        <strong>{notificacao.titulo}</strong>
                                        <small>{notificacao.texto}</small>
                                        <small className="ua-notificacoes__quando">{haQuantoTempo(notificacao.criadoEm)}</small>
                                    </span>
                                </button>
                            </li>
                        ))}
                    </ul>
                </div>
            </OverlayPanel>
        </>
    );
}
