"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const FRENTES = [
    {
        titulo: "Intercâmbio de estudantes",
        icone: "pi pi-send",
        texto: "Um ou dois semestres em uma universidade parceira no exterior, com as disciplinas cursadas reconhecidas no seu histórico."
    },
    {
        titulo: "Convênios internacionais",
        icone: "pi pi-share-alt",
        texto: "Acordos com universidades de vários países para troca de alunos, professores e pesquisadores."
    },
    {
        titulo: "Mobilidade nacional",
        icone: "pi pi-map",
        texto: "Estudar um período em outra universidade brasileira conveniada, conhecendo outras regiões e realidades."
    },
    {
        titulo: "Idiomas",
        icone: "pi pi-language",
        texto: "Cursos e preparação para os exames de proficiência exigidos pelas universidades de destino."
    },
    {
        titulo: "Estudantes estrangeiros",
        icone: "pi pi-globe",
        texto: "Acolhida e apoio a alunos e professores que vêm de outros países para a UniAura."
    },
    {
        titulo: "Pesquisa e projetos em rede",
        icone: "pi pi-sitemap",
        texto: "Projetos conjuntos, publicações e eventos com pesquisadores de instituições parceiras."
    }
];

const MODALIDADES = [
    {
        nome: "Intercâmbio acadêmico",
        texto: "Estudo de um ou dois semestres em uma instituição parceira, com reconhecimento das disciplinas cursadas.",
        duracao: "6 a 12 meses"
    },
    {
        nome: "Curso de curta duração",
        texto: "Escolas de verão e de inverno, cursos de idiomas e programas de imersão em outro país.",
        duracao: "2 a 8 semanas"
    },
    {
        nome: "Dupla titulação",
        texto: "Cursar parte da graduação no exterior e receber o diploma das duas instituições, nos cursos com acordo.",
        duracao: "1 a 2 anos"
    },
    {
        nome: "Mobilidade de professores",
        texto: "Docentes que lecionam, pesquisam ou participam de bancas e eventos em universidades parceiras.",
        duracao: "Conforme o projeto"
    }
];

const REQUISITOS = [
    "Estar regularmente matriculado e ter cumprido a parte mínima do curso definida em edital.",
    "Ter bom desempenho acadêmico, comprovado pelo histórico.",
    "Comprovar proficiência no idioma exigido pela instituição de destino.",
    "Apresentar plano de estudos aprovado pela coordenação do curso.",
    "Não estar com pendências acadêmicas, financeiras ou disciplinares."
];

const ETAPAS = [
    {
        titulo: "Edital",
        texto: "O núcleo divulga as vagas, os destinos, os requisitos e o calendário a cada semestre."
    },
    {
        titulo: "Inscrição e seleção",
        texto: "Envio de histórico, comprovante de idioma e carta de motivação, com avaliação por uma comissão."
    },
    {
        titulo: "Preparação",
        texto: "Plano de estudos, documentos, seguro-saúde, visto e orientação sobre a vida no país de destino."
    },
    {
        titulo: "Estudo no exterior",
        texto: "O aluno cursa as disciplinas e mantém contato com o núcleo e com a coordenação do curso."
    },
    {
        titulo: "Retorno",
        texto: "As disciplinas cursadas são reconhecidas, e o aluno compartilha a experiência com os colegas."
    }
];

const PERGUNTAS = [
    {
        pergunta: "Preciso falar outro idioma para participar?",
        resposta: "Depende do destino. Em países de língua não inglesa, parte dos cursos é oferecida em inglês, mas o domínio do idioma local ajuda muito. O núcleo orienta os exames aceitos."
    },
    {
        pergunta: "As disciplinas que eu cursar fora contam no meu histórico?",
        resposta: "Sim, desde que o plano de estudos tenha sido aprovado antes pela coordenação. Ao voltar, elas são reconhecidas como equivalentes."
    },
    {
        pergunta: "Existe bolsa ou auxílio?",
        resposta: "Alguns programas oferecem bolsas, e o núcleo informa as oportunidades de agências de fomento e das instituições parceiras em cada edital."
    },
    {
        pergunta: "Preciso trancar o curso para viajar?",
        resposta: "Não. O aluno continua vinculado à UniAura durante o intercâmbio, e o período conta como parte do curso."
    },
    {
        pergunta: "Em que momento do curso posso ir?",
        resposta: "Em geral, depois de cumprir os primeiros semestres e antes dos últimos. O edital de cada programa indica o período ideal."
    }
];

// --- PÁGINA INSTITUCIONAL "NÚCLEO DE INTERNACIONALIZAÇÃO E MOBILIDADE ACADÊMICA" ---
export default function NucleoDeInternacionalizacaoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Núcleo de Internacionalização e Mobilidade Acadêmica</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Núcleo de Internacionalização e Mobilidade Acadêmica</h1>
                    <p className="site-pagina-hero-lead">
                        O mundo cabe na sua graduação. O núcleo conecta a UniAura a universidades de outros países e
                        regiões, para alunos e professores estudarem, pesquisarem e viverem outras culturas.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{FRENTES.length}</strong>
                            <span>frentes de atuação</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>{MODALIDADES.length}</strong>
                            <span>modalidades de mobilidade</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Sem trancar</strong>
                            <span>o curso durante o intercâmbio</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- FRENTES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">O que fazemos</span>
                        <h2>Frentes de atuação</h2>
                        <p className="muted">Do intercâmbio ao trabalho conjunto entre pesquisadores.</p>
                    </div>

                    <div className="site-cards">
                        {FRENTES.map((frente) => (
                            <article key={frente.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={frente.icone} />
                                </span>
                                <h3>{frente.titulo}</h3>
                                <p className="muted">{frente.texto}</p>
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
                        <h2>Formas de viver a experiência</h2>
                    </div>

                    <div className="ua-extensao__projetos">
                        {MODALIDADES.map((modalidade) => (
                            <article key={modalidade.nome} className="site-card ua-card ua-extensao__projeto">
                                <h3>{modalidade.nome}</h3>
                                <p className="muted">{modalidade.texto}</p>
                                <span className="ua-extensao__horas"><i className="pi pi-clock" aria-hidden="true" /> {modalidade.duracao}</span>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Durações ilustrativas, definidas em cada edital.</p>
                </div>
            </section>

            {/* --- REQUISITOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Requisitos</span>
                        <h2>O que costuma ser exigido</h2>
                    </div>

                    <div className="site-card ua-card ua-lgpd__compromissos">
                        <ul>
                            {REQUISITOS.map((requisito) => (
                                <li key={requisito}>
                                    <i className="pi pi-check-circle" aria-hidden="true" />
                                    <span>{requisito}</span>
                                </li>
                            ))}
                        </ul>
                    </div>
                </div>
            </section>

            {/* --- ETAPAS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Do edital ao retorno</h2>
                    </div>

                    <ol className="ua-internacional__etapas">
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
                    <h2>Quer estudar em outro país?</h2>
                    <p className="muted">Fale com o núcleo e saiba quais editais estão abertos.</p>
                    <Button label="Falar com o núcleo" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
