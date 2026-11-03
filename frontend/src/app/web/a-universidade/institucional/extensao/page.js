"use client";

import Link             from "next/link";
import { useRouter }    from "next/navigation";
import { Button }       from "primereact/button";

const FRENTES = [
    {
        titulo: "Saúde e bem-estar",
        icone: "pi pi-heart",
        texto: "Mutirões de atendimento, campanhas de prevenção, orientação nutricional e atividades físicas para a comunidade."
    },
    {
        titulo: "Educação e cultura",
        icone: "pi pi-book",
        texto: "Reforço escolar, oficinas de leitura, música, teatro e exposições abertas ao público."
    },
    {
        titulo: "Tecnologia e inovação",
        icone: "pi pi-desktop",
        texto: "Cursos de informática, apoio digital a pequenos negócios e soluções para problemas locais."
    },
    {
        titulo: "Meio ambiente",
        icone: "pi pi-sun",
        texto: "Educação ambiental, hortas comunitárias, reaproveitamento de resíduos e preservação da caatinga."
    },
    {
        titulo: "Direitos e cidadania",
        icone: "pi pi-flag",
        texto: "Orientação jurídica gratuita, defesa de direitos e ações de inclusão e acessibilidade."
    },
    {
        titulo: "Empreendedorismo e trabalho",
        icone: "pi pi-briefcase",
        texto: "Capacitação profissional, incubação de ideias e apoio a cooperativas e a quem quer abrir o próprio negócio."
    }
];

const PROJETOS = [
    {
        nome: "Universidade nas Escolas",
        area: "Educação e cultura",
        texto: "Alunos e professores levam oficinas de ciências, leitura e arte às escolas públicas da região.",
        horas: "20 h por semestre"
    },
    {
        nome: "Saúde na Praça",
        area: "Saúde e bem-estar",
        texto: "Aferição de pressão, orientação sobre alimentação e encaminhamentos, aos sábados, em praças da cidade.",
        horas: "30 h por semestre"
    },
    {
        nome: "Horta Aura",
        area: "Meio ambiente",
        texto: "Horta comunitária mantida em parceria com moradores, que recebem as colheitas e aprendem técnicas de cultivo.",
        horas: "15 h por semestre"
    },
    {
        nome: "Conecta Aura",
        area: "Tecnologia e inovação",
        texto: "Aulas gratuitas de informática básica e segurança digital para idosos e jovens em busca do primeiro emprego.",
        horas: "20 h por semestre"
    }
];

const PASSOS = [
    {
        titulo: "Escolha um projeto",
        texto: "Veja os projetos abertos e a área que combina com o seu curso e o seu interesse."
    },
    {
        titulo: "Inscreva-se",
        texto: "Procure a coordenação de extensão ou fale com a secretaria. Há vagas ao longo do semestre."
    },
    {
        titulo: "Participe",
        texto: "Atue com a orientação de um professor, aplicando o que aprende em sala de aula."
    },
    {
        titulo: "Receba as horas",
        texto: "A participação vale horas de atividades complementares e entra no seu histórico."
    }
];

const PERGUNTAS = [
    {
        pergunta: "Quem pode participar?",
        resposta: "Alunos de qualquer curso e período, professores e funcionários. Muitos projetos também recebem voluntários da comunidade."
    },
    {
        pergunta: "A extensão vale horas complementares?",
        resposta: "Sim. As horas de extensão contam como atividades complementares, até o limite da categoria, que é de 60 horas."
    },
    {
        pergunta: "Preciso ter experiência?",
        resposta: "Não. Cada projeto tem um professor orientador e uma equipe que ensina o que você precisa saber."
    },
    {
        pergunta: "Sou da comunidade e quero propor uma parceria. Como faço?",
        resposta: "Entre em contato pelo site. Organizações, escolas, associações e empresas podem propor ações em conjunto com a universidade."
    },
    {
        pergunta: "Posso criar o meu próprio projeto?",
        resposta: "Pode. Converse com um professor, apresente a ideia à coordenação de extensão e, aprovada, ela recebe orientação e apoio."
    }
];

// --- PÁGINA INSTITUCIONAL "EXTENSÃO" ---
export default function ExtensaoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Extensão</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Extensão</h1>
                    <p className="site-pagina-hero-lead">
                        A universidade também é feita fora do campus. Na extensão, o conhecimento que produzimos chega
                        à comunidade, e o que a comunidade vive volta para a sala de aula.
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
                            <strong>Todos os cursos</strong>
                            <span>podem participar</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>até 60 h</strong>
                            <span>de extensão contam como horas complementares</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- FRENTES DE ATUAÇÃO --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Onde atuamos</span>
                        <h2>Seis frentes de extensão</h2>
                        <p className="muted">Projetos e ações que respondem a necessidades reais da região.</p>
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

            {/* --- PROJETOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Projetos</span>
                        <h2>Projetos em destaque</h2>
                        <p className="muted">Exemplos de ações que podem receber alunos a cada semestre.</p>
                    </div>

                    <div className="ua-extensao__projetos">
                        {PROJETOS.map((projeto) => (
                            <article key={projeto.nome} className="site-card ua-card ua-extensao__projeto">
                                <span className="ua-extensao__area">{projeto.area}</span>
                                <h3>{projeto.nome}</h3>
                                <p className="muted">{projeto.texto}</p>
                                <span className="ua-extensao__horas"><i className="pi pi-clock" aria-hidden="true" /> {projeto.horas}</span>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Projetos ilustrativos, a serem confirmados pela coordenação de extensão.</p>
                </div>
            </section>

            {/* --- COMO PARTICIPAR --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como participar</span>
                        <h2>Da inscrição às horas no histórico</h2>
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
                    <h2>Vamos fazer algo juntos?</h2>
                    <p className="muted">Quer participar de um projeto ou propor uma parceria? Fale com a coordenação de extensão.</p>
                    <Button label="Falar com a extensão" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
