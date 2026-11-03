"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import Link                             from "next/link";
import { Button }                       from "primereact/button";
import { Tag }                          from "primereact/tag";
import { pesquisarEventosAcademicos }   from "@/app/remotes/uniaura/calendario/pesquisarEventosAcademicosRemote";
import { inscreverEmEvento }           from "@/app/remotes/uniaura/calendario/inscreverEmEventoRemote";
import { cancelarInscricaoEmEvento }    from "@/app/remotes/uniaura/calendario/cancelarInscricaoEmEventoRemote";
import { pesquisarMinhasInscricoes }    from "@/app/remotes/uniaura/calendario/pesquisarMinhasInscricoesRemote";
import { notificar }                    from "@/lib/notificar";

const POR_PAGINA = 100;

// --- FILTROS SOBRE O QUE INTERESSA SÃO OS EVENTOS DA UNIVERSIDADE ---
const FILTROS = [
    { 
        valor: "TODOS",     
        rotulo: "Todos" 
    },
    { 
        valor: "EVENTO",    
        rotulo: "Eventos" 
    },
    { 
        valor: "PROVA",     
        rotulo: "Provas" 
    },
    { 
        valor: "MATRICULA", 
        rotulo: "Matrícula" 
    },
    { 
        valor: "RECESSO",   
        rotulo: "Recessos" 
    }
];

/// --- SEVERIDADE E RÓTULO PARA CADA TIPO DE EVENTO ---
const SEVERIDADE = {
    EVENTO: "secondary",
    PROVA: "danger",
    MATRICULA: "info",
    RECESSO: "warning",
    OUTRO: "contrast"
};

// --- RÓTULO PARA CADA TIPO DE EVENTO ---
const ROTULO = {
    EVENTO: "Evento",
    PROVA: "Prova",
    MATRICULA: "Matrícula",
    RECESSO: "Recesso",
    OUTRO: "Outro"
};

// --- "2026-03-15" VIRA A DATA LOCAL ---
const lerData = (texto) => {
    const [ano, mes, dia] = texto.split("-").map(Number);
    return new Date(ano, mes - 1, dia);
};

const formatar = (data) => data.toLocaleDateString("pt-BR", { day: "2-digit", month: "short", year: "numeric" });

// --- EVENTOS DA UNIVERSIDADE, COM FILTRO E INSCRIÇÃO ---
export default function EventosAluno() {
    const [eventos,         setEventos]         = useState([]);
    const [carregando,      setCarregando]      = useState(true);
    const [erro,            setErro]            = useState(false);
    const [filtro,          setFiltro]          = useState("TODOS");
    const [mostrarPassados, setMostrarPassados] = useState(false);
    const [inscricoes,      setInscricoes]      = useState([]);

    // --- BUSCA NO BACKEND OS EVENTOS, COM VAGAS E INSCRITOS, E AS INSCRIÇÕES DO USUÁRIO LOGADO ---
    const carregar = useCallback(async () => {
        const lista = [];
        let total = 0;

        do {
            const resposta = await pesquisarEventosAcademicos({ 
                de: lista.length, 
                qtd: POR_PAGINA, 
                ordem: "+dataInicio" 
            });

            total = resposta.total;
            lista.push(...resposta.lista);

            if (resposta.lista.length === 0) {
                break;
            }
        } while (lista.length < total);

        setEventos(lista
            .filter((evento) => evento.tipo !== "FERIADO")
            .map((evento) => ({
                ...evento,
                inicio: lerData(evento.dataInicio),
                fim: lerData(evento.dataFim ?? evento.dataInicio)
            })));

        const minhas = await pesquisarMinhasInscricoes();

        setInscricoes(minhas.lista.map((inscricao) => inscricao.eventoUid));
    }, []);

    useEffect(() => {
        carregar()
            .catch(() => setErro(true))
            .finally(() => setCarregando(false));
    }, [carregar]);

    // --- INSCREVE OU CANCELA NO BACKEND E RECARREGA, PARA ATUALIZAR AS VAGAS ---
    const alternarInscricao = async (evento) => {
        const inscrito = inscricoes.includes(evento.uid);

        try {
            if (inscrito) {
                await cancelarInscricaoEmEvento({ eventoUid: evento.uid });
                notificar("Inscrição cancelada.", "info");
            } else {
                await inscreverEmEvento({ eventoUid: evento.uid });
                notificar("Inscrição confirmada.", "success");
            }

            await carregar();
        } catch (e) {
            notificar(e.message, "error");
        }
    };

    const hoje = useMemo(() => {
        const agora = new Date();
        return new Date(agora.getFullYear(), agora.getMonth(), agora.getDate());
    }, []);

    const visiveis = eventos.filter((evento) => {
        if (filtro !== "TODOS" && evento.tipo !== filtro) {
            return false;
        }

        if (mostrarPassados) {
            return evento.fim < hoje;
        }

        return evento.fim >= hoje;
    });

    let ordenados;
    if (mostrarPassados) {
        ordenados = [...visiveis].reverse();
    } else {
        ordenados = visiveis;
    }

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Eventos</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Eventos</span>
                </nav>
            </div>

            <section className="ua-card ua-eventos__barra">
                <div className="ua-eventos__filtros" role="group" aria-label="Filtrar por tipo">
                    {FILTROS.map((item) => (
                        <button key={item.valor} type="button" aria-pressed={filtro === item.valor}
                                className={filtro === item.valor ? "ua-eventos__filtro ativo" : "ua-eventos__filtro"}
                                onClick={() => setFiltro(item.valor)}>
                            {item.rotulo}
                        </button>
                    ))}
                </div>

                <Button 
                    type="button" 
                    size="small" 
                    outlined
                    icon={mostrarPassados ? "pi pi-arrow-right" : "pi pi-history"}
                    label={mostrarPassados ? "Ver próximos" : "Ver já realizados"}
                    onClick={() => setMostrarPassados(!mostrarPassados)} 
                />
            </section>

            {carregando && <p className="muted">Carregando os eventos...</p>}

            {erro && (
                <div className="ua-card">
                    <p>Não foi possível carregar os eventos. Tente novamente.</p>
                </div>
            )}

            {!carregando && !erro && ordenados.length === 0 && (
                <div className="ua-card">
                    <p className="muted">
                        {mostrarPassados ? "Nenhum evento realizado nesta categoria." : "Nenhum evento programado nesta categoria."}
                    </p>
                </div>
            )}

            <ul className="ua-eventos__lista">
                {ordenados.map((evento) => {
                    const inscrito = inscricoes.includes(evento.uid);
                    const temLimite = evento.vagas !== null && evento.vagas !== undefined;
                    const esgotado = temLimite && evento.inscritos >= evento.vagas && !inscrito;
                    const mesmoDia = evento.dataInicio === (evento.dataFim ?? evento.dataInicio);

                    return (
                        <li key={evento.uid} className="ua-card ua-eventos__item">
                            <div className="ua-eventos__data" aria-hidden="true">
                                <strong>{String(evento.inicio.getDate()).padStart(2, "0")}</strong>
                                <span>{evento.inicio.toLocaleDateString("pt-BR", { month: "short" }).replace(".", "")}</span>
                            </div>

                            <div className="ua-eventos__corpo">
                                <div className="ua-eventos__titulo">
                                    <h2>{evento.titulo}</h2>
                                    <Tag 
                                        value={ROTULO[evento.tipo] ?? "Outro"} 
                                        severity={SEVERIDADE[evento.tipo] ?? "contrast"} 
                                    />
                                </div>
                                <small className="muted">
                                    {mesmoDia ? formatar(evento.inicio) : `${formatar(evento.inicio)} a ${formatar(evento.fim)}`}
                                </small>
                                {evento.descricao && <p>{evento.descricao}</p>}
                                {evento.tipo === "EVENTO" && (
                                    <small className="muted">
                                        {temLimite ? `${evento.inscritos} de ${evento.vagas} vagas preenchidas` : `${evento.inscritos} inscritos`}
                                    </small>
                                )}
                            </div>

                            {evento.tipo === "EVENTO" && !mostrarPassados && (
                                <Button 
                                    type="button" 
                                    size="small" 
                                    outlined={inscrito}
                                    disabled={esgotado}
                                    icon={inscrito ? "pi pi-check" : "pi pi-ticket"}
                                    label={esgotado ? "Vagas esgotadas" : (inscrito ? "Cancelar inscrição" : "Inscrever-se")}
                                    onClick={() => alternarInscricao(evento)} 
                                />
                            )}
                        </li>
                    );
                })}
            </ul>
        </div>
    );
}
