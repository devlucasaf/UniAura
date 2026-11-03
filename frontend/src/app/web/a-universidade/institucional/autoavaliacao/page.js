"use client";

import Link             from "next/link";
import { useRouter }    from "next/navigation";
import { Button }       from "primereact/button";

// --- DADOS ILUSTRATIVOS PARA A PÁGINA DE AUTOAVALIAÇÃO ---
const DIMENSOES = [
    {
        titulo: "Ensino e aprendizagem",
        icone: "pi pi-book",
        texto: "Qualidade das aulas, dos planos de ensino, dos materiais e da avaliação do aprendizado."
    },
    {
        titulo: "Corpo docente",
        icone: "pi pi-graduation-cap",
        texto: "Titulação, didática, disponibilidade para atendimento e pontualidade dos professores."
    },
    {
        titulo: "Infraestrutura",
        icone: "pi pi-building",
        texto: "Salas, laboratórios, biblioteca, acessibilidade e conservação dos espaços."
    },
    {
        titulo: "Atendimento e gestão",
        icone: "pi pi-comments",
        texto: "Secretaria, coordenação, ouvidoria, canais digitais e transparência das decisões."
    },
    {
        titulo: "Extensão e pesquisa",
        icone: "pi pi-search",
        texto: "Projetos, grupos de estudo, iniciação científica e a relação com a comunidade."
    },
    {
        titulo: "Permanência e egressos",
        icone: "pi pi-users",
        texto: "Apoio ao estudante, acompanhamento de quem concluiu o curso e inserção profissional."
    }
];

// --- ETAPAS ILUSTRATIVAS DO CICLO DE AUTOAVALIAÇÃO ---
const ETAPAS = [
    {
        titulo: "Planejamento",
        texto: "A comissão define o calendário, as dimensões e os instrumentos do ciclo."
    },
    {
        titulo: "Sensibilização",
        texto: "Alunos, professores e colaboradores são convidados a participar."
    },
    {
        titulo: "Coleta",
        texto: "Questionários anônimos, rodas de conversa e análise de indicadores da universidade."
    },
    {
        titulo: "Divulgação e ação",
        texto: "Os resultados são publicados e viram metas e melhorias para o ciclo seguinte."
    }
];

// --- RESULTADOS ILUSTRATIVOS DE UM CICLO DE AUTOAVALIAÇÃO ---
const RESULTADOS = [
    { 
        dimensao: "Ensino e aprendizagem", 
        nota: 86 
    },
    { 
        dimensao: "Corpo docente", 
        nota: 90 
    },
    { 
        dimensao: "Infraestrutura", 
        nota: 78 
    },
    { 
        dimensao: "Atendimento e gestão", 
        nota: 82 
    },
    { 
        dimensao: "Extensão e pesquisa", 
        nota: 74 
    },
    { 
        dimensao: "Permanência e egressos", 
        nota: 80 
    }
];

// -- PERGUNTAS FREQUENTES ILUSTRATIVAS SOBRE O CICLO DE AUTOAVALIAÇÃO ---
const PERGUNTAS = [
    {
        pergunta: "Quem pode participar?",
        resposta: "Alunos, professores, funcionários e egressos. Cada grupo recebe um questionário adequado à sua realidade."
    },
    {
        pergunta: "As respostas são anônimas?",
        resposta: "Sim. Os resultados são tratados de forma agregada e ninguém é identificado, em conformidade com a LGPD."
    },
    {
        pergunta: "O que acontece com os resultados?",
        resposta: "Eles são divulgados em relatório público e orientam o plano de melhorias do ciclo seguinte. Os problemas mais citados viram metas."
    },
    {
        pergunta: "Com que frequência a avaliação é feita?",
        resposta: "Um ciclo completo acontece a cada ano, com uma coleta de dados no segundo semestre."
    },
    {
        pergunta: "Quero fazer uma sugestão fora do período da avaliação. É possível?",
        resposta: "Sim. A ouvidoria e o canal de contato recebem sugestões e críticas durante o ano todo."
    }
];

// --- PÁGINA INSTITUCIONAL "AUTOAVALIAÇÃO" ---
export default function AutoavaliacaoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Autoavaliação</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Autoavaliação</h1>
                    <p className="site-pagina-hero-lead">
                        A UniAura se olha no espelho todo ano. Com a participação de quem vive a universidade,
                        identificamos o que vai bem e o que precisa melhorar.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{DIMENSOES.length}</strong>
                            <span>dimensões avaliadas</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>1 por ano</strong>
                            <span>ciclo completo de avaliação</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>100%</strong>
                            <span>anônimo e público no resultado</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- DIMENSÕES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">O que é avaliado</span>
                        <h2>Seis dimensões da vida universitária</h2>
                        <p className="muted">Da sala de aula ao atendimento, tudo o que afeta a experiência de quem estuda e trabalha aqui.</p>
                    </div>

                    <div className="site-cards">
                        {DIMENSOES.map((dimensao) => (
                            <article key={dimensao.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={dimensao.icone} />
                                </span>
                                <h3>{dimensao.titulo}</h3>
                                <p className="muted">{dimensao.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- ETAPAS DO CICLO --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>As etapas de cada ciclo</h2>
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

            {/* --- RESULTADOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Resultados</span>
                        <h2>Satisfação por dimensão</h2>
                        <p className="muted">Exemplo de como os resultados são apresentados. Os números reais serão publicados após o primeiro ciclo.</p>
                    </div>

                    <div className="site-card ua-card ua-autoavaliacao__resultados">
                        <ul>
                            {RESULTADOS.map((resultado) => (
                                <li key={resultado.dimensao}>
                                    <span className="rotulo">{resultado.dimensao}</span>
                                    <div className="barra" role="progressbar" aria-valuemin={0} aria-valuemax={100}
                                            aria-valuenow={resultado.nota} aria-label={`${resultado.dimensao}: ${resultado.nota}%`}>
                                        <div className="preenchimento" style={{ width: `${resultado.nota}%` }} />
                                    </div>
                                    <span className="valor">{resultado.nota}%</span>
                                </li>
                            ))}
                        </ul>
                    </div>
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
                    <h2>A sua opinião muda a universidade</h2>
                    <p className="muted">Quer sugerir uma melhoria ou saber quando começa o próximo ciclo? Fale com a gente.</p>
                    <Button 
                        label="Falar com a comissão" 
                        size="large" 
                        onClick={() => router.push("/web/contato")} 
                    />
                </div>
            </section>
        </>
    );
}
