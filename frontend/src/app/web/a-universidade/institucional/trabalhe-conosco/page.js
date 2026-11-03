"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const AREAS = [
    {
        titulo: "Docência",
        icone: "pi pi-book",
        texto: "Professores para a graduação, com titulação mínima de especialização, conforme a disciplina e o curso."
    },
    {
        titulo: "Técnico-administrativo",
        icone: "pi pi-briefcase",
        texto: "Secretaria, financeiro, biblioteca, tecnologia, manutenção e demais áreas de apoio à universidade."
    },
    {
        titulo: "Pesquisa e extensão",
        icone: "pi pi-search",
        texto: "Pesquisadores e profissionais para projetos, laboratórios e ações com a comunidade."
    },
    {
        titulo: "Estágio",
        icone: "pi pi-users",
        texto: "Vagas para estudantes que querem aprender na prática em áreas administrativas e acadêmicas."
    }
];

const BENEFICIOS = [
    {
        titulo: "Formação continuada",
        icone: "pi pi-chart-line",
        texto: "Incentivo a cursos, congressos e pós-graduação para quem trabalha na universidade."
    },
    {
        titulo: "Bolsas de estudo",
        icone: "pi pi-wallet",
        texto: "Desconto em cursos da UniAura para colaboradores e, em alguns casos, para dependentes."
    },
    {
        titulo: "Saúde e bem-estar",
        icone: "pi pi-heart",
        texto: "Plano de saúde, apoio psicológico e programas de qualidade de vida."
    },
    {
        titulo: "Ambiente de aprendizado",
        icone: "pi pi-globe",
        texto: "Biblioteca, laboratórios, eventos e convivência com uma comunidade acadêmica diversa."
    },
    {
        titulo: "Igualdade e respeito",
        icone: "pi pi-shield",
        texto: "Salários e promoções com critérios claros, e relatório público de igualdade salarial."
    },
    {
        titulo: "Equilíbrio entre vida e trabalho",
        icone: "pi pi-clock",
        texto: "Calendário acadêmico previsível, recessos e flexibilidade, conforme a função."
    }
];

// --- VAGAS ILUSTRATIVAS, ATÉ EXISTIR UM CADASTRO REAL DE VAGAS ---
const VAGAS = [
    {
        cargo: "Professor(a) de Algoritmos e Estruturas de Dados",
        area: "Docência",
        local: "Xique-Xique, BA",
        regime: "Parcial ou integral"
    },
    {
        cargo: "Professor(a) de Anatomia Humana",
        area: "Docência",
        local: "Xique-Xique, BA",
        regime: "Horista"
    },
    {
        cargo: "Analista de Suporte em Tecnologia da Informação",
        area: "Técnico-administrativo",
        local: "Xique-Xique, BA",
        regime: "Tempo integral"
    },
    {
        cargo: "Estagiário(a) de Secretaria Acadêmica",
        area: "Estágio",
        local: "Xique-Xique, BA",
        regime: "6 horas por dia"
    }
];

const ETAPAS = [
    {
        titulo: "Inscrição",
        texto: "Envio do currículo e dos documentos pedidos no edital, dentro do prazo da vaga."
    },
    {
        titulo: "Análise do currículo",
        texto: "A equipe confere formação, experiência e os requisitos exigidos para a função."
    },
    {
        titulo: "Prova ou aula teste",
        texto: "Para docentes, uma aula teste com banca. Para as demais funções, prova ou desafio prático."
    },
    {
        titulo: "Entrevista",
        texto: "Conversa com o gestor da área e com a equipe de pessoas."
    },
    {
        titulo: "Resultado e contratação",
        texto: "Os resultados são comunicados a todos os candidatos, e o aprovado recebe a lista de documentos."
    }
];

const PERGUNTAS = [
    {
        pergunta: "Como me candidato a uma vaga?",
        resposta: "Envie o seu currículo pelo canal de contato do site, informando no assunto a vaga ou a área de interesse."
    },
    {
        pergunta: "Posso me inscrever sem que exista uma vaga aberta?",
        resposta: "Sim. O banco de talentos guarda o seu currículo por um ano, e a equipe entra em contato quando surgir uma oportunidade na sua área."
    },
    {
        pergunta: "Quais documentos preciso apresentar?",
        resposta: "O edital de cada vaga lista os documentos. Em geral, são currículo, comprovante de formação e documento de identificação."
    },
    {
        pergunta: "O processo é igual para todos?",
        resposta: "Sim. Os critérios de avaliação são os mesmos para todas as pessoas, e os dados dos candidatos são tratados conforme a LGPD."
    },
    {
        pergunta: "Vocês contratam pessoas com deficiência?",
        resposta: "Sim. Há vagas reservadas conforme a lei, e a universidade faz as adaptações necessárias nas etapas do processo e no local de trabalho."
    }
];

// --- PÁGINA INSTITUCIONAL "TRABALHE CONOSCO": ÁREAS, BENEFÍCIOS, VAGAS, PROCESSO SELETIVO E PERGUNTAS ---
export default function TrabalheConoscoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Trabalhe conosco</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Trabalhe conosco</h1>
                    <p className="site-pagina-hero-lead">
                        Venha fazer parte de uma universidade que valoriza quem ensina, pesquisa e cuida. Veja as
                        oportunidades para professores, técnicos e estagiários.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{AREAS.length}</strong>
                            <span>áreas de atuação</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Banco de talentos</strong>
                            <span>currículos guardados por um ano</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Processo aberto</strong>
                            <span>critérios iguais para todos</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- ÁREAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Onde você pode atuar</span>
                        <h2>Áreas de atuação</h2>
                    </div>

                    <div className="site-cards ua-relatorio__quatro">
                        {AREAS.map((area) => (
                            <article key={area.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={area.icone} />
                                </span>
                                <h3>{area.titulo}</h3>
                                <p className="muted">{area.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- VAGAS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Oportunidades</span>
                        <h2>Vagas em destaque</h2>
                        <p className="muted">Para se candidatar, envie o currículo pelo canal de contato.</p>
                    </div>

                    <div className="ua-trabalhe__vagas">
                        {VAGAS.map((vaga) => (
                            <article key={vaga.cargo} className="site-card ua-card ua-trabalhe__vaga">
                                <div>
                                    <span className="ua-extensao__area">{vaga.area}</span>
                                    <h3>{vaga.cargo}</h3>
                                    <p className="muted">
                                        <i className="pi pi-map-marker" aria-hidden="true" /> {vaga.local} · {vaga.regime}
                                    </p>
                                </div>
                                <Button label="Candidatar-se" outlined onClick={() => router.push("/web/contato")} />
                            </article>
                        ))}
                    </div>

                </div>
            </section>

            {/* --- BENEFÍCIOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Por que a UniAura</span>
                        <h2>O que oferecemos</h2>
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

            {/* --- PROCESSO SELETIVO --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Etapas do processo seletivo</h2>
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
                    <h2>Não achou a vaga ideal?</h2>
                    <p className="muted">Envie o seu currículo para o banco de talentos e conversamos quando surgir uma oportunidade.</p>
                    <Button label="Enviar currículo" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
