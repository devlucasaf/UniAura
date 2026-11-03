"use client";

import { useEffect, useState }              from "react";
import Link                                 from "next/link";
import { ProgressBar }                      from "primereact/progressbar";
import { consultarMeuHistoricoEscolar }     from "@/app/remotes/uniaura/academico/consultarMeuHistoricoEscolarRemote";

const PERIODOS = {
    BIMESTRE_1: "1º bimestre",
    BIMESTRE_2: "2º bimestre",
    BIMESTRE_3: "3º bimestre",
    BIMESTRE_4: "4º bimestre",
    RECUPERACAO_FINAL: "Recuperação final"
};

const TIPOS = {
    PROVA: "Prova",
    TRABALHO: "Trabalho",
    PARTICIPACAO: "Participação",
    OUTRO: "Outro"
};

const formatarNumero = (valor) => (valor === null || valor === undefined ? "—" : Number(valor).toLocaleString("pt-BR", { minimumFractionDigits: 1, maximumFractionDigits: 2 }));

// --- HISTÓRICO ESCOLAR EM DADOS: NOTAS, MÉDIA E FREQUÊNCIA DE CADA DISCIPLINA ---
export default function HistoricoEscolar() {
    const [historico, setHistorico] = useState(null);
    const [estado,    setEstado]    = useState("carregando");
    const [mensagem,  setMensagem]  = useState("");

    useEffect(() => {
        consultarMeuHistoricoEscolar()
            .then((dados) => { setHistorico(dados); setEstado("pronto"); })
            .catch((erro) => { setMensagem(erro?.message ?? ""); setEstado("erro"); });
    }, []);

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Histórico escolar</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Histórico escolar</span>
                </nav>
            </div>

            {estado === "carregando" && <p className="muted">Carregando o seu histórico...</p>}

            {estado === "erro" && (
                <div className="ua-card">
                    <p>{mensagem || "Não foi possível carregar o seu histórico. Tente novamente."}</p>
                </div>
            )}

            {estado === "pronto" && (
                <>
                    <section className="ua-card ua-curriculo__resumo">
                        <div>
                            <span className="ua-trilha__curso">{historico.matriculaRA}</span>
                            <h2>{historico.alunoNome}</h2>
                            {historico.curso && <p className="muted">{historico.curso}</p>}
                        </div>
                        <div className="ua-trilha__numeros">
                            <span><b>{formatarNumero(historico.mediaGeral)}</b> média geral</span>
                            <span><b>{historico.disciplinas.length}</b> disciplinas</span>
                        </div>
                    </section>

                    {historico.disciplinas.length === 0 && (
                        <div className="ua-card">
                            <p className="muted">Ainda não há disciplinas nem notas no seu histórico. Elas aparecem quando você é matriculado em uma turma e o professor lança as notas.</p>
                        </div>
                    )}

                    <ul className="ua-avaliacao__lista">
                        {historico.disciplinas.map((disciplina) => (
                            <li key={`${disciplina.disciplinaCodigo}-${disciplina.turmaCodigo}`} className="ua-card ua-historico__item">
                                <div className="ua-historico__cabeca">
                                    <div>
                                        <strong>{disciplina.disciplinaNome}</strong>
                                        <small className="muted">{disciplina.professorNome} · turma {disciplina.turmaCodigo} · {disciplina.cargaHoraria} h</small>
                                    </div>
                                    <div className="ua-historico__media">
                                        <span>Média</span>
                                        <b>{formatarNumero(disciplina.media)}</b>
                                    </div>
                                </div>

                                {disciplina.notas.length === 0 ? (
                                    <p className="muted">Nenhuma nota lançada ainda.</p>
                                ) : (
                                    <ul className="ua-historico__notas">
                                        {disciplina.notas.map((nota, indice) => (
                                            <li key={indice}>
                                                <span>{TIPOS[nota.tipoAvaliacao] ?? nota.tipoAvaliacao} · {PERIODOS[nota.periodoAvaliacao] ?? nota.periodoAvaliacao}</span>
                                                <span className="muted">peso {formatarNumero(nota.peso)}</span>
                                                <b>{formatarNumero(nota.valor)}</b>
                                            </li>
                                        ))}
                                    </ul>
                                )}

                                <div className="ua-historico__frequencia">
                                    <span className="muted">
                                        {disciplina.totalAulas === 0
                                            ? "Frequência ainda não lançada"
                                            : `${disciplina.faltas} falta(s) em ${disciplina.totalAulas} aula(s) · ${formatarNumero(disciplina.percentualPresenca)}% de presença`}
                                    </span>
                                    {disciplina.totalAulas > 0 && (
                                        <ProgressBar value={Number(disciplina.percentualPresenca)} showValue={false} style={{ height: "6px" }} />
                                    )}
                                </div>
                            </li>
                        ))}
                    </ul>

                    <p className="muted ua-cartoes__nota">
                        Para o documento oficial em PDF, com código de verificação, procure a secretaria.
                    </p>
                </>
            )}
        </div>
    );
}
