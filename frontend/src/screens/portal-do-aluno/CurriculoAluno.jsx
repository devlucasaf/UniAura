"use client";

import { useEffect, useState }          from "react";
import Link                             from "next/link";
import { pesquisarDisciplinasDoAluno }  from "@/app/remotes/uniaura/academico/pesquisarDisciplinasDoAlunoRemote";

// --- CURRÍCULO: TODAS AS DISCIPLINAS DO CURSO, SEPARADAS POR SEMESTRE ---
export default function CurriculoAluno() {
    const [curso,    setCurso]    = useState(null);
    const [estado,   setEstado]   = useState("carregando");
    const [mensagem, setMensagem] = useState("");

    useEffect(() => {
        pesquisarDisciplinasDoAluno()
            .then((dados) => { setCurso(dados); setEstado("pronto"); })
            .catch((erro) => { setMensagem(erro?.message ?? ""); setEstado("erro"); });
    }, []);

    const atual = curso ? Math.min(curso.semestreAtual ?? 1, curso.matriz.length) : 1;
    const totalDisciplinas = curso?.matriz.reduce((soma, semestre) => soma + semestre.disciplinas.length, 0) ?? 0;

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Currículo</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Currículo</span>
                </nav>
            </div>

            {estado === "carregando" && <p className="muted">Carregando a matriz do seu curso...</p>}

            {estado === "erro" && (
                <div className="ua-card">
                    <p>{mensagem || "Não foi possível carregar a matriz do seu curso. Tente novamente."}</p>
                </div>
            )}

            {curso && (
                <>
                    <section className="ua-card ua-curriculo__resumo">
                        <div>
                            <span className="ua-trilha__curso">{curso.nivel} · {curso.modalidade}</span>
                            <h2>{curso.titulo}</h2>
                        </div>
                        <div className="ua-trilha__numeros">
                            <span><b>{curso.matriz.length}</b> semestres</span>
                            <span><b>{totalDisciplinas}</b> disciplinas</span>
                            {curso.cargaHoraria ? <span><b>{curso.cargaHoraria}</b> horas</span> : null}
                        </div>
                    </section>

                    {/* --- UM BLOCO POR SEMESTRE: BOTÃO À ESQUERDA E AS MATÉRIAS À DIREITA --- */}
                    <ol className="ua-curriculo__lista">
                        {curso.matriz.map((itemDaMatriz) => {
                            const numero = itemDaMatriz.semestre;
                            let situacao = "futuro";
                            if (numero < atual) {
                                situacao = "feito";
                            } else if (numero === atual) {
                                situacao = "atual";
                            }

                            return (
                                <li key={numero} className={`ua-curriculo__semestre ${situacao}`}>
                                    <span className="ua-curriculo__botao">
                                        {numero}º semestre
                                        {situacao === "atual" && <small>Em andamento</small>}
                                        {situacao === "feito" && <small>Concluído</small>}
                                    </span>

                                    <ul className="ua-curriculo__materias">
                                        {itemDaMatriz.disciplinas.map((disciplina) => (
                                            <li key={disciplina}>{disciplina}</li>
                                        ))}
                                    </ul>
                                </li>
                            );
                        })}
                    </ol>
                </>
            )}
        </div>
    );
}
