"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

// --- NOMES ILUSTRATIVOS: TROCAR PELOS DIRIGENTES REAIS ANTES DE PUBLICAR ---
const REITORIA = {
    nome: "Nome do(a) Reitor(a)",
    cargo: "Reitoria",
    resumo: "Representa a universidade, preside o Conselho Universitário e responde pela gestão acadêmica, administrativa e financeira.",
    contato: "reitoria@uniaura.edu.br"
};

// --- NOMES DOS DIRETORES ---
const DIRETORIAS = [
    {
        nome: "Vanessa Soares",
        cargo: "Vice-Reitoria",
        resumo: "Substitui a reitoria e coordena o planejamento institucional."
    },
    {
        nome: "Carlos Mendes",
        cargo: "Pró-Reitoria de Graduação",
        resumo: "Cuida dos cursos de graduação, currículos, calendário e qualidade do ensino."
    },
    {
        nome: "Hugo Oliveira",
        cargo: "Pró-Reitoria de Pesquisa e Extensão",
        resumo: "Apoia a iniciação científica, os grupos de estudo e os projetos com a comunidade."
    },
    {
        nome: "Fernanda Lima",
        cargo: "Pró-Reitoria de Administração",
        resumo: "Responde pelas finanças, pela infraestrutura, pelas compras e pela tecnologia."
    },
    {
        nome: "Mariana Costa",
        cargo: "Direção de Assuntos Estudantis",
        resumo: "Acolhe os alunos e cuida de permanência, acessibilidade, bolsas e apoio psicopedagógico."
    },
    {
        nome: "Leanderson Silva",
        cargo: "Ouvidoria",
        resumo: "Recebe sugestões, elogios, reclamações e denúncias, e acompanha cada caso até a resposta."
    }
];

// --- NOMES DOS COLEGIADOS ---
const COLEGIADOS = [
    {
        titulo: "Conselho Universitário",
        texto: "Órgão máximo da universidade: define as políticas gerais, aprova o estatuto e o orçamento.",
        icone: "pi pi-sitemap"
    },
    {
        titulo: "Conselho de Ensino, Pesquisa e Extensão",
        texto: "Decide sobre currículos, abertura de cursos, regras acadêmicas e projetos.",
        icone: "pi pi-book"
    },
    {
        titulo: "Colegiados de curso",
        texto: "Reúnem coordenação, professores e estudantes de cada curso para decidir sobre o dia a dia da graduação.",
        icone: "pi pi-users"
    }
];

// --- PERGUNTAS FREQUENTES ---
const PERGUNTAS = [
    {
        pergunta: "Como falo com a reitoria?",
        resposta: "Pelo canal de contato do site ou pelo e-mail da reitoria. Para assuntos acadêmicos, comece pela coordenação do seu curso, que costuma resolver mais rápido."
    },
    {
        pergunta: "Quem escolhe os dirigentes?",
        resposta: "Os cargos seguem o estatuto e o regimento da universidade, que definem mandatos e a forma de escolha de cada função."
    },
    {
        pergunta: "Os estudantes participam das decisões?",
        resposta: "Sim. Há representantes estudantis nos colegiados de curso e nos conselhos, com direito a voz e a voto."
    },
    {
        pergunta: "Onde vejo as decisões dos conselhos?",
        resposta: "As atas e resoluções ficam à disposição da comunidade. A secretaria informa como consultá-las."
    }
];

// --- INICIAIS DO NOME, PARA O AVATAR ---
const iniciais = (nome, cargo) => {
    const base = nome.startsWith("Nome") ? cargo : nome;

    return base.split(" ").filter((palavra) => /^[A-ZÁÉÍÓÚÂÊÔÃÕÇ]/.test(palavra)).slice(0, 2).map((palavra) => palavra[0]).join("");
};

// --- PÁGINA INSTITUCIONAL "CORPO DIRETIVO" ---
export default function CorpoDiretivoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Corpo diretivo</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Corpo diretivo</h1>
                    <p className="site-pagina-hero-lead">
                        Conheça as pessoas e os órgãos que coordenam a Universidade Aura de Xique Xique e
                        tomam as decisões que movem a instituição.
                    </p>
                </div>
            </section>

            {/* --- REITORIA --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Liderança</span>
                        <h2>Reitoria</h2>
                    </div>

                    <article className="site-card ua-card ua-diretivo__destaque">
                        <span className="ua-diretivo__avatar ua-diretivo__avatar--grande" aria-hidden="true">
                            {iniciais(REITORIA.nome, REITORIA.cargo)}
                        </span>
                        <div>
                            <h3>{REITORIA.nome}</h3>
                            <p className="ua-diretivo__cargo">{REITORIA.cargo}</p>
                            <p className="muted">{REITORIA.resumo}</p>
                            <a className="ua-link-destaque" href={`mailto:${REITORIA.contato}`}>
                                <i className="pi pi-envelope" aria-hidden="true" /> {REITORIA.contato}
                            </a>
                        </div>
                    </article>
                </div>
            </section>

            {/* --- DIRETORIAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Equipe</span>
                        <h2>Pró-reitorias e diretorias</h2>
                        <p className="muted">Cada área cuida de uma parte da vida universitária.</p>
                    </div>

                    <div className="site-cards">
                        {DIRETORIAS.map((pessoa) => (
                            <article key={pessoa.cargo} className="site-card ua-card ua-diretivo__pessoa">
                                <span className="ua-diretivo__avatar" aria-hidden="true">{iniciais(pessoa.nome, pessoa.cargo)}</span>
                                <h3>{pessoa.cargo}</h3>
                                <p className="ua-diretivo__cargo">{pessoa.nome}</p>
                                <p className="muted">{pessoa.resumo}</p>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Nomes ilustrativos, a serem substituídos pelos dirigentes reais.</p>
                </div>
            </section>

            {/* --- COLEGIADOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Decisões</span>
                        <h2>Conselhos e colegiados</h2>
                        <p className="muted">As decisões importantes são tomadas em grupo, com representantes de toda a comunidade.</p>
                    </div>

                    <div className="site-cards">
                        {COLEGIADOS.map((colegiado) => (
                            <article key={colegiado.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={colegiado.icone} />
                                </span>
                                <h3>{colegiado.titulo}</h3>
                                <p className="muted">{colegiado.texto}</p>
                            </article>
                        ))}
                    </div>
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
                    <h2>Quer falar com a direção?</h2>
                    <p className="muted">Envie a sua mensagem e ela será encaminhada à área responsável.</p>
                    <Button 
                        label="Entrar em contato" 
                        size="large" 
                        onClick={() => router.push("/web/contato")} 
                    />
                </div>
            </section>
        </>
    );
}
