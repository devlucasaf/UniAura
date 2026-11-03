"use client";

import { useEffect, useState }          from "react";
import Link                             from "next/link";
import { ProgressBar }                  from "primereact/progressbar";
import { consultarMeuPerfilDeAluno }    from "@/app/remotes/uniaura/aluno/consultarMeuPerfilDeAlunoRemote";
import { pesquisarDisciplinasDoAluno }  from "@/app/remotes/uniaura/academico/pesquisarDisciplinasDoAlunoRemote";

const TURNOS = {
    MANHA: "Matutino",
    TARDE: "Vespertino",
    NOITE: "Noturno"
};

const LIMITE_FALTAS = 15;

// --- FORMATAÇÃO DE DATA PARA EXIBIÇÃO NO PORTAL DO ALUNO ---
const formatarData = (texto) => {
    if (!texto) {
        return "—";
    }

    const [ano, mes, dia] = texto.split("-").map(Number);
    return new Date(ano, mes - 1, dia).toLocaleDateString("pt-BR");
};

// --- CONTATOS DOS SETORES, OS MESMOS DO FALE CONOSCO ---
const SETORES = [
    { 
        nome: "Secretaria Acadêmica", 
        email: "secretaria@uniaura.edu.br", 
        assunto: "Matrícula, histórico, declarações e trancamento" 
    },
    { 
        nome: "Financeiro", 
        email: "financeiro@uniaura.edu.br", 
        assunto: "Mensalidades, boletos, bolsas e negociação" 
    },
    { 
        nome: "Coordenação de Curso", 
        email: "coordenacao@uniaura.edu.br", 
        assunto: "Disciplinas, plano de ensino e aproveitamento" 
    },
    { 
        nome: "Biblioteca", 
        email: "biblioteca@uniaura.edu.br", 
        assunto: "Empréstimos, reservas, multas e acervo" 
    }
];

// --- INFORMAÇÕES DOS ALUNO NO CURSO ---
export default function InformacoesAluno() {
    const [perfil,      setPerfil]      = useState(null);
    const [curso,       setCurso]       = useState(null);
    const [carregando,  setCarregando]  = useState(true);

    useEffect(() => {
        Promise.allSettled([consultarMeuPerfilDeAluno(), pesquisarDisciplinasDoAluno()])
            .then(([resultadoPerfil, resultadoCurso]) => {
                if (resultadoPerfil.status === "fulfilled") {
                    setPerfil(resultadoPerfil.value);
                }

                if (resultadoCurso.status === "fulfilled") {
                    setCurso(resultadoCurso.value);
                }
            })
            .finally(() => setCarregando(false));
    }, []);

    let totalSemestres;
    if (curso && curso.matriz) {
        totalSemestres = curso.matriz.length;
    } else {
        totalSemestres = 0;
    }

    let semestre;
    if (curso) {
        let semestreAtual;
        if (curso.semestreAtual != null) {
            semestreAtual = curso.semestreAtual;
        } else {
            semestreAtual = 1;
        }

        if (semestreAtual > totalSemestres) {
            semestre = totalSemestres;
        } else {
            semestre = semestreAtual;
        }
    } else {
        semestre = null;
    }

    let progresso;
    if (totalSemestres > 0) {
        progresso = Math.round((semestre / totalSemestres) * 100);
    } else {
        progresso = 0;
    }

    const dados = [
        { 
            rotulo: "Nome", 
            valor: perfil?.nome 
        },
        { 
            rotulo: "Matrícula (RA)", 
            valor: perfil?.matriculaRA 
        },
        { 
            rotulo: "Curso", 
            valor: curso?.titulo ?? perfil?.curso 
        },
        { 
            rotulo: "Nível e modalidade", 
            valor: curso ? `${curso.nivel} · ${curso.modalidade}` : null 
        },
        { 
            rotulo: "Turno", 
            valor: TURNOS[curso?.turno ?? perfil?.turno] 
        },
        { 
            rotulo: "Ingresso", 
            valor: perfil ? formatarData(perfil.dataIngresso) : null 
        },
        { 
            rotulo: "Semestre atual", 
            valor: semestre ? `${semestre}º de ${totalSemestres}` : null 
        },
        { 
            rotulo: "Carga horária do curso", 
            valor: curso?.cargaHoraria ? `${curso.cargaHoraria} horas` : null 
        },
        { 
            rotulo: "E-mail institucional", 
            valor: perfil?.email 
        }
    ];

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Informações</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Informações</span>
                </nav>
            </div>

            {carregando && <p className="muted">Carregando suas informações...</p>}

            {!carregando && !perfil && !curso && (
                <div className="ua-card">
                    <p>Não foi possível carregar as suas informações. Tente novamente.</p>
                </div>
            )}

            {(perfil || curso) && (
                <>
                    <section className="ua-card" aria-labelledby="tituloDadosCurso">
                        <h2 id="tituloDadosCurso" className="ua-complementares__titulo">Você no curso</h2>

                        <dl className="ua-info__dados">
                            {dados.filter((item) => item.valor).map((item) => (
                                <div key={item.rotulo}>
                                    <dt>{item.rotulo}</dt>
                                    <dd>{item.valor}</dd>
                                </div>
                            ))}
                        </dl>

                        {curso && (
                            <div className="ua-info__progresso">
                                <span className="muted">{progresso}% do curso percorrido</span>
                                <ProgressBar value={progresso} showValue={false} style={{ height: "8px" }} />
                            </div>
                        )}

                        <p className="muted ua-info__editar">
                            Dados errados? Atualize em <Link href="/portal-do-aluno/cadastro?editar=1" className="ua-link-destaque">Editar cadastro</Link>.
                        </p>
                    </section>

                    <div className="ua-aluno-colunas">
                        <section className="ua-card" aria-labelledby="tituloRegras">
                            <h2 id="tituloRegras" className="ua-complementares__titulo">Regras acadêmicas</h2>
                            <ul className="ua-info__lista">
                                <li>O limite é de {LIMITE_FALTAS} faltas por disciplina no semestre.</li>
                                <li>Faltas e menções são lançadas pelo professor de cada disciplina.</li>
                                <li>As horas de atividades complementares são exigidas para a conclusão do curso.</li>
                                <li>Rematrícula e matrícula em disciplinas acontecem a cada semestre, conforme o calendário.</li>
                            </ul>
                            <p className="muted ua-info__editar">
                                Veja as datas no <Link href="/portal-do-aluno/dashboard/academico/calendario" className="ua-link-destaque">calendário acadêmico</Link>.
                            </p>
                        </section>

                        <section className="ua-card" aria-labelledby="tituloSetores">
                            <h2 id="tituloSetores" className="ua-complementares__titulo">Onde pedir ajuda</h2>
                            <ul className="ua-info__setores">
                                {SETORES.map((setor) => (
                                    <li key={setor.nome}>
                                        <strong>{setor.nome}</strong>
                                        <small className="muted">{setor.assunto}</small>
                                        <a href={`mailto:${setor.email}`} className="ua-link-destaque">{setor.email}</a>
                                    </li>
                                ))}
                            </ul>
                        </section>
                    </div>
                </>
            )}
        </div>
    );
}
