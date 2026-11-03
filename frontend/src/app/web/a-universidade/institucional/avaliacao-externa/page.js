"use client";

import Link             from "next/link";
import { useRouter }    from "next/navigation";
import { Button }       from "primereact/button";

// --- AVALIADORES EXTERNOS ---
const AVALIADORES = [
    {
        titulo: "Ministério da Educação",
        imagem: "/uniaura/app/img/mec.jpg",
        texto: "Credenciamento da universidade e reconhecimento dos cursos de graduação."
    },
    {
        titulo: "Avaliação de cursos",
        icone: "pi pi-verified",
        texto: "Comissões de especialistas visitam a instituição e analisam projeto pedagógico, professores e estrutura."
    },
    {
        titulo: "Desempenho dos estudantes",
        icone: "pi pi-chart-line",
        texto: "Exames nacionais medem o que os alunos aprenderam ao longo da graduação."
    },
    {
        titulo: "Conselhos profissionais",
        icone: "pi pi-briefcase",
        texto: "Entidades de classe acompanham os cursos que formam para profissões regulamentadas."
    },
    {
        titulo: "Rankings e prêmios",
        icone: "troféu",
        texto: "Levantamentos independentes comparam as universidades em ensino, pesquisa e mercado."
    },
    {
        titulo: "Auditorias e controle",
        icone: "pi pi-shield",
        texto: "Prestação de contas e conformidade com as normas educacionais e de proteção de dados."
    }
];

/// --- ETAPAS DA AVALIAÇÃO EXTERNA ---
const ETAPAS = [
    {
        titulo: "Autoestudo",
        texto: "A universidade reúne dados, documentos e a sua autoavaliação."
    },
    {
        titulo: "Visita dos avaliadores",
        texto: "Uma comissão externa conhece a estrutura, conversa com a comunidade e confere as informações."
    },
    {
        titulo: "Relatório",
        texto: "Os avaliadores atribuem conceitos e registram pontos fortes e fragilidades."
    },
    {
        titulo: "Plano de melhorias",
        texto: "O resultado é divulgado e vira ações com prazo e responsável."
    }
];

// --- ESCALA DE CONCEITOS USADA NAS AVALIAÇÕES EXTERNAS ---
const CONCEITOS = [
    {
        nota: 5,
        leitura: "Excelente"
    },
    { 
        nota: 4, 
        leitura: "Muito bom" 
    },
    { 
        nota: 3, 
        leitura: "Satisfatório" 
    },
    { 
        nota: 2, 
        leitura: "Insuficiente" 
    },
    { 
        nota: 1, 
        leitura: "Muito insuficiente" 
    }
];

/// --- PERGUNTAS FREQUENTES ---
const PERGUNTAS = [
    {
        pergunta: "A avaliação externa é obrigatória?",
        resposta: "Sim. Toda instituição de ensino superior passa por avaliações periódicas para manter o credenciamento e o reconhecimento dos seus cursos."
    },
    {
        pergunta: "Onde posso ver os resultados da UniAura?",
        resposta: "Os conceitos e relatórios são publicados nesta página assim que cada ciclo é concluído. Até lá, a secretaria informa os dados oficiais."
    },
    {
        pergunta: "Um conceito baixo muda alguma coisa para o aluno?",
        resposta: "Ele gera um plano de melhorias com prazo. Em casos graves, o órgão avaliador pode impor medidas, sempre protegendo a continuidade dos estudos dos alunos."
    },
    {
        pergunta: "Posso participar de uma avaliação externa?",
        resposta: "Sim. As comissões costumam conversar com alunos, professores e funcionários durante a visita, e a participação é voluntária."
    },
    {
        pergunta: "Qual a diferença para a autoavaliação?",
        resposta: "Na autoavaliação a própria comunidade da universidade se avalia. Na avaliação externa, quem avalia são pessoas de fora, o que traz um olhar independente."
    }
];

// --- PÁGINA INSTITUCIONAL "AVALIAÇÃO EXTERNA" ---
export default function AvaliacaoExternaPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Avaliação externa</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Avaliação externa</h1>
                    <p className="site-pagina-hero-lead">
                        Quem olha de fora enxerga o que a gente já se acostumou a ver. As avaliações externas conferem
                        a qualidade da UniAura e dos seus cursos com independência.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{AVALIADORES.length}</strong>
                            <span>frentes de avaliação externa</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>1 a 5</strong>
                            <span>escala de conceitos</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Público</strong>
                            <span>todo resultado é divulgado</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- QUEM AVALIA --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Quem avalia</span>
                        <h2>Seis olhares de fora da universidade</h2>
                        <p className="muted">Cada frente analisa um aspecto diferente da instituição.</p>
                    </div>

                    <div className="site-cards">
                        {AVALIADORES.map((avaliador) => (
                            <article key={avaliador.titulo} className="site-card ua-card">
                                {avaliador.imagem && (
                                    <img 
                                        className="ua-externa__logo" 
                                        src={avaliador.imagem} 
                                        alt="Logotipo do Ministério da Educação" 
                                    />
                                )}
                                {avaliador.icone === "troféu" && (
                                    <span className="site-card-icon ua-externa__trofeu" aria-hidden="true">
                                        <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="currentColor"
                                                strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                                            <path d="M8 21h8"></path>
                                            <path d="M12 17v4"></path>
                                            <path d="M7 4h10v5a5 5 0 0 1-10 0V4Z"></path>
                                            <path d="M17 5h3v2a3 3 0 0 1-3 3"></path>
                                            <path d="M7 5H4v2a3 3 0 0 0 3 3"></path>
                                        </svg>
                                    </span>
                                )}
                                {avaliador.icone && avaliador.icone !== "troféu" && (
                                    <span className="site-card-icon" aria-hidden="true">
                                        <i className={avaliador.icone} />
                                    </span>
                                )}
                                <h3>{avaliador.titulo}</h3>
                                <p className="muted">{avaliador.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- ETAPAS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Da visita ao plano de melhorias</h2>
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

            {/* --- ESCALA DE CONCEITOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Conceitos</span>
                        <h2>Como ler uma nota</h2>
                        <p className="muted">Os resultados das avaliações externas usam uma escala de 1 a 5.</p>
                    </div>

                    <div className="site-card ua-card ua-externa__escala">
                        <ul>
                            {CONCEITOS.map((conceito) => (
                                <li key={conceito.nota} data-nota={conceito.nota}>
                                    <span className="nota">{conceito.nota}</span>
                                    <span className="leitura">{conceito.leitura}</span>
                                    <div className="barra" aria-hidden="true">
                                        <div className="preenchimento" style={{ width: `${conceito.nota * 20}%` }} />
                                    </div>
                                </li>
                            ))}
                        </ul>
                        <p className="muted ua-autoavaliacao__aviso">
                            Os conceitos da UniAura serão publicados aqui após o primeiro ciclo de avaliação.
                        </p>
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
                    <h2>Quer conhecer os dados oficiais?</h2>
                    <p className="muted">A secretaria informa os resultados e os documentos de cada avaliação.</p>
                    <Button 
                        label="Falar com a secretaria" 
                        size="large" 
                        onClick={() => router.push("/web/contato")} 
                    />
                </div>
            </section>
        </>
    );
}
