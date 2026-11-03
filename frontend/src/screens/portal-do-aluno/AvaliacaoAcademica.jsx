"use client";

import { useCallback, useEffect, useState } from "react";
import Link                     from "next/link";
import { Button }               from "primereact/button";
import { Dialog }               from "primereact/dialog";
import { InputTextarea }        from "primereact/inputtextarea";
import { notificar }            from "@/lib/notificar";
import { pesquisarMinhasTurmasDoSemestre } from "@/app/remotes/uniaura/academico/pesquisarMinhasTurmasDoSemestreRemote";
import { registrarAvaliacaoDocente }       from "@/app/remotes/uniaura/avaliacaoDocente/registrarAvaliacaoDocenteRemote";

// --- CRITÉRIOS AVALIADOS, DE 1 A 5 ESTRELAS ---
const CRITERIOS = [
    { 
        chave: "didatica",        
        rotulo: "Didática" 
    },
    { 
        chave: "pontualidade",   
        rotulo: "Pontualidade" 
    },
    { 
        chave: "disponibilidade", 
        rotulo: "Disponibilidade" 
    }
];

const FORMULARIO_VAZIO = { 
    didatica: 0, 
    pontualidade: 0, 
    disponibilidade: 0, 
    comentario: "" 
};

// --- LINHA DE ESTRELAS CLICÁVEIS ---
function Estrelas({ valor, aoEscolher, rotulo }) {
    return (
        <span className="ua-estrelas" role="radiogroup" aria-label={rotulo}>
            {[1, 2, 3, 4, 5].map((nota) => (
                <button key={nota} type="button" role="radio" aria-checked={valor === nota} aria-label={`${nota} de 5`}
                        className={nota <= valor ? "ua-estrelas__estrela cheia" : "ua-estrelas__estrela"} onClick={() => aoEscolher(nota)}>
                    <i className={nota <= valor ? "pi pi-star-fill" : "pi pi-star"} aria-hidden="true" />
                </button>
            ))}
        </span>
    );
}

// --- AVALIAÇÃO ACADÊMICA: O ALUNO AVALIA O PROFESSOR DE CADA DISCIPLINA EM QUE ESTÁ MATRICULADO ---
export default function AvaliacaoAcademica() {
    const [turmas,     setTurmas]     = useState([]);
    const [estado,     setEstado]     = useState("carregando");
    const [mensagem,   setMensagem]   = useState("");
    const [escolhida,  setEscolhida]  = useState(null);
    const [formulario, setFormulario] = useState(FORMULARIO_VAZIO);
    const [semNota,    setSemNota]    = useState(false);
    const [enviando,   setEnviando]   = useState(false);

    // --- BUSCA NO BACKEND AS DISCIPLINAS DO ALUNO E QUAIS ELE JÁ AVALIOU ---
    const carregar = useCallback(async () => {
        try {
            const dados = await pesquisarMinhasTurmasDoSemestre();

            setTurmas(dados.lista);
            setEstado("pronto");
        } catch (erro) {
            setMensagem(erro?.message ?? "");
            setEstado("erro");
        }
    }, []);

    useEffect(() => {
        carregar();
    }, [carregar]);

    const abrir = (turma) => {
        setFormulario(FORMULARIO_VAZIO);
        setSemNota(false);
        setEscolhida(turma);
    };

    const enviar = async (evento) => {
        evento.preventDefault();

        if (!formulario.didatica || !formulario.pontualidade || !formulario.disponibilidade) {
            setSemNota(true);
            return;
        }

        setEnviando(true);
        try {
            await registrarAvaliacaoDocente({
                turmaDisciplinaUid: escolhida.turmaDisciplinaUid,
                notaDidatica: formulario.didatica,
                notaPontualidade: formulario.pontualidade,
                notaDisponibilidade: formulario.disponibilidade,
                comentario: formulario.comentario.trim() || null
            });
            setEscolhida(null);
            notificar("Avaliação registrada. Obrigado!", "success");
            await carregar();
        } catch (erro) {
            notificar(erro.message, "error");
        } finally {
            setEnviando(false);
        }
    };

    const avaliadas = turmas.filter((turma) => turma.jaAvaliada).length;

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Avaliação acadêmica</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Avaliação acadêmica</span>
                </nav>
            </div>

            {estado === "carregando" && <p className="muted">Carregando as suas disciplinas...</p>}

            {estado === "erro" && (
                <div className="ua-card">
                    <p>{mensagem || "Não foi possível carregar as suas disciplinas. Tente novamente."}</p>
                </div>
            )}

            {estado === "pronto" && turmas.length === 0 && (
                <div className="ua-card">
                    <p>Você ainda não está matriculado em nenhuma turma, então não há disciplinas para avaliar. A secretaria faz a matrícula na turma do semestre.</p>
                </div>
            )}

            {estado === "pronto" && turmas.length > 0 && (
                <>
                    <section className="ua-card ua-curriculo__resumo">
                        <div>
                            <span className="ua-trilha__curso">Semestre atual</span>
                            <h2>Avalie os seus professores</h2>
                            <p className="muted">A avaliação é anônima para o professor e só pode ser enviada uma vez por disciplina.</p>
                        </div>
                        <div className="ua-trilha__numeros">
                            <span><b>{avaliadas}</b> de {turmas.length} avaliadas</span>
                        </div>
                    </section>

                    <ul className="ua-avaliacao__lista">
                        {turmas.map((turma) => (
                            <li key={turma.turmaDisciplinaUid} className="ua-card ua-avaliacao__item">
                                <div>
                                    <strong>{turma.disciplinaNome}</strong>
                                    <small className="muted">
                                        {turma.professorNome} · {turma.jaAvaliada ? "Avaliação enviada" : "Ainda não avaliada"}
                                    </small>
                                </div>
                                <Button
                                    type="button"
                                    size="small"
                                    outlined={turma.jaAvaliada}
                                    disabled={turma.jaAvaliada}
                                    label={turma.jaAvaliada ? "Avaliada" : "Avaliar"}
                                    icon={turma.jaAvaliada ? "pi pi-check" : "pi pi-star"}
                                    onClick={() => abrir(turma)}
                                />
                            </li>
                        ))}
                    </ul>
                </>
            )}

            <Dialog header={escolhida ? `Avaliar: ${escolhida.disciplinaNome}` : ""} visible={Boolean(escolhida)} onHide={() => setEscolhida(null)}
                    style={{ width: "min(30rem, 94vw)" }} draggable={false} dismissableMask>
                <form className="ua-avaliacao__form" onSubmit={enviar} noValidate>
                    {CRITERIOS.map((criterio) => (
                        <div key={criterio.chave} className="ua-avaliacao__criterio">
                            <span>{criterio.rotulo}</span>
                            <Estrelas valor={formulario[criterio.chave]} rotulo={criterio.rotulo}
                                      aoEscolher={(nota) => { setSemNota(false); setFormulario({ ...formulario, [criterio.chave]: nota }); }} />
                        </div>
                    ))}

                    {semNota && <small className="ua-erro-campo">Dê uma nota de 1 a 5 em todos os critérios.</small>}

                    <div className="ua-avaliacao__comentario">
                        <label htmlFor="avComentario">Comentário (opcional)</label>
                        <InputTextarea id="avComentario" rows={4} maxLength={1000} value={formulario.comentario}
                                       onChange={(e) => setFormulario({ ...formulario, comentario: e.target.value })} />
                        <small className="muted">{formulario.comentario.length} / 1000 caracteres</small>
                    </div>

                    <div className="ua-avaliacao__acoes">
                        <Button type="button" label="Cancelar" text onClick={() => setEscolhida(null)} />
                        <Button type="submit" label="Enviar avaliação" icon="pi pi-send" loading={enviando} />
                    </div>
                </form>
            </Dialog>
        </div>
    );
}
