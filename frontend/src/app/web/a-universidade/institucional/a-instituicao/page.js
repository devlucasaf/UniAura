"use client";

import Link                  from "next/link";
import { useRouter }         from "next/navigation";
import { Button }            from "primereact/button";
import { cards, filtros }    from "@/data/cursosCatalogo";

// --- TEXTOS DE IDENTIDADE ILUSTRATIVOS ---
const IDENTIDADE = [
    {
        titulo: "Missão",
        icone: "pi pi-flag",
        texto: "Formar pessoas competentes, críticas e comprometidas com a sociedade, por meio de ensino de qualidade, pesquisa e extensão."
    },
    {
        titulo: "Visão",
        icone: "pi pi-eye",
        texto: "Ser reconhecida como uma universidade inovadora e inclusiva, que transforma o semiárido e inspira o país."
    },
    {
        titulo: "Valores",
        icone: "pi pi-heart",
        texto: "Ética, respeito à diversidade, excelência acadêmica, compromisso social, transparência e responsabilidade com o meio ambiente."
    }
];

// --- PILARES ILUSTRATIVOS ---
const PILARES = [
    {
        titulo: "Ensino",
        icone: "pi pi-book",
        texto: "Cursos de graduação com projetos pedagógicos atualizados e foco na prática profissional."
    },
    {
        titulo: "Pesquisa",
        icone: "pi pi-search",
        texto: "Iniciação científica, grupos de estudo e laboratórios, com temas ligados à realidade da região."
    },
    {
        titulo: "Extensão",
        icone: "pi pi-users",
        texto: "Projetos e ações que levam o conhecimento da universidade à comunidade."
    },
    {
        titulo: "Acolhimento",
        icone: "pi pi-shield",
        texto: "Apoio pedagógico e psicossocial, acessibilidade e permanência estudantil."
    }
];

// --- LINKS ILUSTRATIVOS PARA OUTRAS PÁGINAS DO INSTITUCIONAL ---
const LINKS = [
    {
        titulo: "Nossa história",
        texto: "Os marcos que construíram a trajetória da UniAura.",
        rota: "/web/a-universidade/sobre/historia"
    },
    {
        titulo: "Estrutura física",
        texto: "Salas, laboratórios, biblioteca e espaços de convivência.",
        rota: "/web/a-universidade/sobre/estrutura-fisica"
    },
    {
        titulo: "Regimento universitário",
        texto: "As normas que organizam a vida acadêmica e administrativa.",
        rota: "/web/a-universidade/sobre/regimento-universitario"
    },
    {
        titulo: "Corpo diretivo",
        texto: "Quem coordena a universidade e os órgãos de decisão.",
        rota: "/web/a-universidade/institucional/corpo-diretivo"
    },
    {
        titulo: "Autoavaliação",
        texto: "Como a universidade se avalia a cada ano.",
        rota: "/web/a-universidade/institucional/autoavaliacao"
    },
    {
        titulo: "Avaliação externa",
        texto: "Os olhares de fora sobre a qualidade da instituição.",
        rota: "/web/a-universidade/institucional/avaliacao-externa"
    }
];

// --- PERGUNTAS FREQUENTES ILUSTRATIVAS ---
const PERGUNTAS = [
    {
        pergunta: "Onde fica a UniAura?",
        resposta: "A Universidade Aura de Xique Xique fica em Xique-Xique, na Bahia. Os endereços e os canais de atendimento estão na página de contato."
    },
    {
        pergunta: "A UniAura é pública ou privada?",
        resposta: "Esta informação consta no regimento universitário e no estatuto da instituição. A secretaria pode orientar sobre os detalhes."
    },
    {
        pergunta: "Como conheço as regras da universidade?",
        resposta: "O regimento universitário reúne as normas acadêmicas e administrativas. Ele pode ser consultado na página dedicada a ele, no menu Sobre."
    },
    {
        pergunta: "Como acompanho a qualidade da instituição?",
        resposta: "Pelas páginas de autoavaliação e de avaliação externa, que divulgam os resultados dos ciclos de avaliação."
    }
];

// --- PÁGINA INSTITUCIONAL "A INSTITUIÇÃO" ---
export default function AInstituicaoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">A Instituição</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>A Instituição</h1>
                    <p className="site-pagina-hero-lead">
                        A Universidade Aura de Xique Xique reúne ensino, pesquisa e extensão para formar profissionais
                        e cidadãos, com os pés na realidade da região e o olhar no mundo.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{cards.length}</strong>
                            <span>cursos de graduação</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>{Math.max(filtros.length - 1, 0)}</strong>
                            <span>áreas do conhecimento</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>3 pilares</strong>
                            <span>ensino, pesquisa e extensão</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- MISSÃO, VISÃO E VALORES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Nossa identidade</span>
                        <h2>Missão, visão e valores</h2>
                    </div>

                    <div className="site-cards">
                        {IDENTIDADE.map((item) => (
                            <article key={item.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={item.icone} />
                                </span>
                                <h3>{item.titulo}</h3>
                                <p className="muted">{item.texto}</p>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Textos ilustrativos, a serem confirmados pela reitoria.</p>
                </div>
            </section>

            {/* --- PILARES --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">O que fazemos</span>
                        <h2>Os pilares da universidade</h2>
                    </div>

                    <div className="site-cards ua-relatorio__quatro">
                        {PILARES.map((pilar) => (
                            <article key={pilar.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={pilar.icone} />
                                </span>
                                <h3>{pilar.titulo}</h3>
                                <p className="muted">{pilar.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- ATALHOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Conheça mais</span>
                        <h2>Documentos e informações da instituição</h2>
                    </div>

                    <div className="site-cards">
                        {LINKS.map((link) => (
                            <Link key={link.rota} href={link.rota} className="site-card ua-card ua-instituicao__atalho">
                                <h3>{link.titulo}</h3>
                                <p className="muted">{link.texto}</p>
                                <span className="ua-instituicao__ver">Ver mais <i className="pi pi-arrow-right" aria-hidden="true" /></span>
                            </Link>
                        ))}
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
                    <h2>Quer conhecer a UniAura de perto?</h2>
                    <p className="muted">Veja os cursos ou fale com a gente.</p>
                    <Button label="Conhecer os cursos" size="large" onClick={() => router.push("/web/cursos/graduacao-presencial")} />
                </div>
            </section>
        </>
    );
}
