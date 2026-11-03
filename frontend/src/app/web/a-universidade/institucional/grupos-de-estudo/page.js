"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const BENEFICIOS = [
    {
        titulo: "Aprender em grupo",
        icone: "pi pi-users",
        texto: "Explicar um assunto para os colegas é uma das melhores maneiras de entendê-lo de verdade."
    },
    {
        titulo: "Preparar-se para provas",
        icone: "pi pi-check-square",
        texto: "Resolver listas e simulados juntos ajuda a identificar o que ainda precisa de reforço."
    },
    {
        titulo: "Iniciar na pesquisa",
        icone: "pi pi-search",
        texto: "Os grupos são a porta de entrada para a iniciação científica e para a publicação de trabalhos."
    },
    {
        titulo: "Contar horas",
        icone: "pi pi-clock",
        texto: "A participação regular vale horas de atividades complementares, na categoria Ensino ou Pesquisa."
    },
    {
        titulo: "Fazer contatos",
        icone: "pi pi-comments",
        texto: "Conheça alunos de outros períodos e cursos, e professores que podem orientar o seu caminho."
    },
    {
        titulo: "Espaço para estudar",
        icone: "pi pi-building",
        texto: "Os grupos reconhecidos podem reservar salas de estudo e usar a biblioteca em horários especiais."
    }
];

// --- ÁREAS ILUSTRATIVAS, A SEREM CONFIRMADAS COM AS COORDENAÇÕES ---
const GRUPOS = [
    {
        nome: "Algoritmos e Programação Competitiva",
        area: "Tecnologia",
        texto: "Resolução de problemas, estruturas de dados e preparação para maratonas de programação.",
        encontros: "Terças, 18h30"
    },
    {
        nome: "Cálculo em Foco",
        area: "Engenharias e Exatas",
        texto: "Revisão e aprofundamento de cálculo, álgebra e física para quem quer ir além da sala de aula.",
        encontros: "Quartas, 12h"
    },
    {
        nome: "Leitura e Escrita Acadêmica",
        area: "Humanas",
        texto: "Leitura de textos, normas da ABNT, escrita de artigos e preparação do trabalho de conclusão de curso.",
        encontros: "Quintas, 18h"
    },
    {
        nome: "Saúde e Evidências",
        area: "Saúde",
        texto: "Discussão de casos, leitura de artigos científicos e estudo de protocolos clínicos.",
        encontros: "Sextas, 12h"
    },
    {
        nome: "Ateliê Visual",
        area: "Artes e Comunicação",
        texto: "Troca de referências, críticas de portfólio e projetos coletivos de design e artes visuais.",
        encontros: "Segundas, 18h"
    },
    {
        nome: "Direito em Debate",
        area: "Negócios e Direito",
        texto: "Estudo de casos, simulação de júri e debate de temas atuais da legislação.",
        encontros: "Quartas, 18h30"
    }
];

const PASSOS = [
    {
        titulo: "Encontre ou monte um grupo",
        texto: "Entre em um grupo existente ou reúna pelo menos três colegas em torno de um tema."
    },
    {
        titulo: "Escolha um professor",
        texto: "Todo grupo tem um professor orientador, que ajuda a definir o plano de estudos."
    },
    {
        titulo: "Registre o grupo",
        texto: "Informe o tema, os integrantes e os horários à coordenação do curso."
    },
    {
        titulo: "Encontre-se com regularidade",
        texto: "Os encontros acontecem toda semana ou a cada quinze dias, com registro de presença."
    }
];

const PERGUNTAS = [
    {
        pergunta: "Preciso ser de um curso específico?",
        resposta: "Não. Os grupos são abertos a todos os cursos, e os mais interessantes costumam misturar áreas diferentes."
    },
    {
        pergunta: "Posso participar de mais de um grupo?",
        resposta: "Pode, desde que consiga cumprir os encontros. As horas são contadas pela presença em cada grupo."
    },
    {
        pergunta: "Qual o mínimo de integrantes para criar um grupo?",
        resposta: "Três alunos e um professor orientador. Não há limite máximo, mas grupos entre cinco e doze pessoas funcionam melhor."
    },
    {
        pergunta: "Os encontros precisam ser presenciais?",
        resposta: "Não. Podem ser presenciais, online ou mistos. O importante é manter a regularidade e registrar a presença."
    },
    {
        pergunta: "Quantas horas complementares vale a participação?",
        resposta: "A coordenação define a carga de cada grupo. Em geral, são de 10 a 30 horas por semestre, dentro dos limites de cada categoria."
    }
];

// --- PÁGINA INSTITUCIONAL "GRUPOS DE ESTUDO": BENEFÍCIOS, GRUPOS, COMO CRIAR E PERGUNTAS ---
export default function GruposDeEstudoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Grupos de Estudo</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Grupos de Estudo</h1>
                    <p className="site-pagina-hero-lead">
                        Estudar acompanhado rende mais. Os grupos reúnem alunos e professores para aprender, pesquisar
                        e trocar ideias sobre temas em comum.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{GRUPOS.length}+</strong>
                            <span>grupos ativos em várias áreas</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>3 alunos</strong>
                            <span>bastam para criar um grupo</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Vale horas</strong>
                            <span>de atividades complementares</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- BENEFÍCIOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Por que participar</span>
                        <h2>O que você ganha em um grupo</h2>
                    </div>

                    <div className="site-cards">
                        {BENEFICIOS.map((beneficio) => (
                            <article key={beneficio.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={beneficio.icone} />
                                </span>
                                <h3>{beneficio.titulo}</h3>
                                <p className="muted">{beneficio.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- GRUPOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Grupos</span>
                        <h2>Alguns grupos para conhecer</h2>
                        <p className="muted">Exemplos de grupos de várias áreas, com os dias de encontro.</p>
                    </div>

                    <div className="ua-extensao__projetos">
                        {GRUPOS.map((grupo) => (
                            <article key={grupo.nome} className="site-card ua-card ua-extensao__projeto">
                                <span className="ua-extensao__area">{grupo.area}</span>
                                <h3>{grupo.nome}</h3>
                                <p className="muted">{grupo.texto}</p>
                                <span className="ua-extensao__horas"><i className="pi pi-calendar" aria-hidden="true" /> {grupo.encontros}</span>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Grupos e horários ilustrativos, a serem confirmados pelas coordenações.</p>
                </div>
            </section>

            {/* --- COMO CRIAR --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como criar</span>
                        <h2>Do primeiro encontro ao grupo registrado</h2>
                    </div>

                    <ol className="ua-atividades__passos">
                        {PASSOS.map((passo, indice) => (
                            <li key={passo.titulo} className="site-card ua-card">
                                <span className="ua-atividades__passo-numero" aria-hidden="true">{indice + 1}</span>
                                <h3>{passo.titulo}</h3>
                                <p className="muted">{passo.texto}</p>
                            </li>
                        ))}
                    </ol>
                </div>
            </section>

            {/* --- PERGUNTAS FREQUENTES --- */}
            <section className="site-section">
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

            <section className="site-section site-section-alt">
                <div className="site-container site-cta-final">
                    <h2>Quer entrar ou criar um grupo?</h2>
                    <p className="muted">Fale com a coordenação do seu curso e comece a estudar em grupo.</p>
                    <Button label="Entrar em contato" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
