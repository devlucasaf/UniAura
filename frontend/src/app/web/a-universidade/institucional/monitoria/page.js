"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const PAPEIS = [
    {
        titulo: "Para quem é monitor",
        icone: "pi pi-star",
        texto: "Aprofunda o conhecimento ao ensinar, ganha experiência didática, recebe certificado e soma horas complementares."
    },
    {
        titulo: "Para quem recebe",
        icone: "pi pi-users",
        texto: "Tira dúvidas com alguém que já passou pela disciplina e conta com um reforço nos horários combinados."
    },
    {
        titulo: "Para o professor",
        icone: "pi pi-id-card",
        texto: "Ganha um apoio para atender mais alunos e acompanha de perto as dificuldades de cada turma."
    }
];

const MODALIDADES = [
    {
        nome: "Monitoria voluntária",
        texto: "Sem bolsa. O aluno atua pelo aprendizado e recebe certificado e horas de atividades complementares.",
        carga: "4 a 8 h por semana"
    },
    {
        nome: "Monitoria remunerada",
        texto: "Com bolsa paga pela universidade, para um número limitado de vagas por semestre, escolhidas em processo seletivo.",
        carga: "8 a 12 h por semana"
    }
];

const REQUISITOS = [
    "Estar regularmente matriculado e ter cursado a disciplina com bom desempenho.",
    "Ter disponibilidade de horário compatível com a monitoria.",
    "Contar com a indicação ou a anuência do professor da disciplina.",
    "Não ter pendências disciplinares ou na biblioteca."
];

const ETAPAS = [
    {
        titulo: "Edital",
        texto: "A coordenação publica as vagas, as disciplinas e os prazos de inscrição a cada semestre."
    },
    {
        titulo: "Inscrição",
        texto: "O aluno se inscreve, informa a disciplina e anexa o histórico acadêmico."
    },
    {
        titulo: "Seleção",
        texto: "O professor avalia o histórico e, quando há mais candidatos que vagas, aplica uma entrevista ou prova."
    },
    {
        titulo: "Atuação",
        texto: "O monitor assina o termo, define os horários e atua ao longo do semestre, com relatório ao final."
    }
];

const ATIVIDADES = [
    "Plantão de dúvidas em horários fixos, presencial ou online.",
    "Resolução de listas de exercícios e revisão antes das provas.",
    "Apoio em laboratórios e aulas práticas.",
    "Organização de materiais de estudo e resumos para a turma."
];

const PERGUNTAS = [
    {
        pergunta: "Qualquer disciplina tem monitoria?",
        resposta: "Não. As vagas são abertas por edital, em geral para disciplinas com muita procura por reforço ou com laboratório."
    },
    {
        pergunta: "Posso ser monitor logo no primeiro semestre?",
        resposta: "É preciso já ter cursado a disciplina em que vai atuar, por isso a monitoria costuma começar a partir do segundo semestre."
    },
    {
        pergunta: "Quantas horas complementares a monitoria vale?",
        resposta: "A carga cumprida e comprovada conta como atividade complementar na categoria Ensino, até o limite de 60 horas."
    },
    {
        pergunta: "A monitoria atrapalha as minhas aulas?",
        resposta: "Não deveria. Os horários são combinados para não coincidir com as suas aulas, e a carga semanal é limitada."
    },
    {
        pergunta: "Como peço ajuda de um monitor?",
        resposta: "Procure o plantão da disciplina, divulgado pelo professor e pela coordenação. Não precisa de inscrição, basta aparecer."
    }
];

// --- PÁGINA INSTITUCIONAL "MONITORIA": QUEM GANHA, MODALIDADES, REQUISITOS, ETAPAS E PERGUNTAS ---
export default function MonitoriaPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Monitoria</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Monitoria</h1>
                    <p className="site-pagina-hero-lead">
                        Alunos que já dominam uma disciplina ajudam os colegas a aprendê-la, com a orientação de um
                        professor. Quem ensina aprende duas vezes.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>2</strong>
                            <span>modalidades: voluntária e remunerada</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>até 60 h</strong>
                            <span>contam como atividades complementares</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Todo semestre</strong>
                            <span>novo edital com vagas e prazos</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- QUEM GANHA --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Por que existe</span>
                        <h2>Todo mundo sai ganhando</h2>
                    </div>

                    <div className="site-cards">
                        {PAPEIS.map((papel) => (
                            <article key={papel.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={papel.icone} />
                                </span>
                                <h3>{papel.titulo}</h3>
                                <p className="muted">{papel.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- MODALIDADES --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Modalidades</span>
                        <h2>Voluntária ou remunerada</h2>
                    </div>

                    <div className="ua-extensao__projetos">
                        {MODALIDADES.map((modalidade) => (
                            <article key={modalidade.nome} className="site-card ua-card ua-extensao__projeto">
                                <h3>{modalidade.nome}</h3>
                                <p className="muted">{modalidade.texto}</p>
                                <span className="ua-extensao__horas"><i className="pi pi-clock" aria-hidden="true" /> {modalidade.carga}</span>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Cargas ilustrativas, a serem definidas em edital.</p>
                </div>
            </section>

            {/* --- REQUISITOS E ATIVIDADES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-cards ua-marca__duas-colunas">
                        <article className="site-card ua-card ua-marca__pratica ua-marca__pratica--certo">
                            <h3><i className="pi pi-check-circle" aria-hidden="true" /> Requisitos para ser monitor</h3>
                            <ul>
                                {REQUISITOS.map((requisito) => <li key={requisito}>{requisito}</li>)}
                            </ul>
                        </article>

                        <article className="site-card ua-card ua-marca__pratica">
                            <h3><i className="pi pi-list" aria-hidden="true" /> O que o monitor faz</h3>
                            <ul>
                                {ATIVIDADES.map((atividade) => <li key={atividade}>{atividade}</li>)}
                            </ul>
                        </article>
                    </div>
                </div>
            </section>

            {/* --- ETAPAS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Do edital ao relatório final</h2>
                    </div>

                    <ol className="ua-atividades__passos">
                        {ETAPAS.map((etapa, indice) => (
                            <li key={etapa.titulo} className="site-card ua-card">
                                <span className="ua-atividades__passo-numero" aria-hidden="true">{indice + 1}</span>
                                <h3>{etapa.titulo}</h3>
                                <p className="muted">{etapa.texto}</p>
                            </li>
                        ))}
                    </ol>
                </div>
            </section>

            {/* --- PERGUNTAS FREQUENTES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Dúvidas</span>
                        <h2>Perguntas frequentes</h2>
                    </div>

                    <div className="ua-atividades__faq">
                        {PERGUNTAS.map((item) => (
                            <details key={item.pergunta} className="site-card ua-card">
                                <summary>{item.pergunta}</summary>
                                <p className="muted">{item.resposta}</p>
                            </details>
                        ))}
                    </div>
                </div>
            </section>

            <section className="site-section">
                <div className="site-container site-cta-final">
                    <h2>Quer ser monitor ou receber apoio?</h2>
                    <p className="muted">Fale com a coordenação do seu curso e saiba quais disciplinas têm vagas.</p>
                    <Button label="Entrar em contato" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
