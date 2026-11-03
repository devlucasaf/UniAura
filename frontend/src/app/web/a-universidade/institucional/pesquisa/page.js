"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const LINHAS = [
    {
        titulo: "Tecnologia e computação",
        icone: "pi pi-desktop",
        texto: "Inteligência artificial, ciência de dados, sistemas de informação e segurança digital."
    },
    {
        titulo: "Engenharias e materiais",
        icone: "pi pi-cog",
        texto: "Energia, automação, construção sustentável e novos materiais aplicados à realidade da região."
    },
    {
        titulo: "Saúde e bem-estar",
        icone: "pi pi-heart",
        texto: "Saúde coletiva, nutrição, reabilitação e cuidados com populações em situação de vulnerabilidade."
    },
    {
        titulo: "Meio ambiente e semiárido",
        icone: "pi pi-sun",
        texto: "Convivência com o semiárido, recursos hídricos, biodiversidade da caatinga e energias renováveis."
    },
    {
        titulo: "Sociedade, educação e direito",
        icone: "pi pi-users",
        texto: "Políticas públicas, desenvolvimento local, práticas de ensino e direitos humanos."
    },
    {
        titulo: "Artes, comunicação e cultura",
        icone: "pi pi-palette",
        texto: "Patrimônio cultural, produção artística, mídia e linguagens contemporâneas."
    }
];

const ESTRUTURA = [
    {
        titulo: "Laboratórios",
        icone: "pi pi-database",
        texto: "Espaços equipados para experimentos, simulações e desenvolvimento de protótipos."
    },
    {
        titulo: "Grupos de pesquisa",
        icone: "pi pi-sitemap",
        texto: "Equipes de professores e alunos reunidas em torno de uma linha de investigação."
    },
    {
        titulo: "Biblioteca e periódicos",
        icone: "pi pi-book",
        texto: "Acervo, bases de dados e acesso a revistas científicas nacionais e internacionais."
    }
];

const PROGRAMAS = [
    {
        nome: "Iniciação científica",
        texto: "O aluno de graduação participa de um projeto, com orientação de um professor, desde o primeiro ano.",
        carga: "Bolsa ou voluntária"
    },
    {
        nome: "Trabalho de conclusão de curso",
        texto: "Pesquisa individual ou em dupla, que termina em um trabalho apresentado a uma banca.",
        carga: "Último ano"
    },
    {
        nome: "Eventos científicos",
        texto: "Semana de Ciência e Tecnologia, seminários e jornadas para apresentar resultados.",
        carga: "Anual"
    },
    {
        nome: "Publicação",
        texto: "Apoio à escrita de artigos, resumos e capítulos de livro, com revisão por professores.",
        carga: "Contínuo"
    }
];

const PASSOS = [
    {
        titulo: "Escolha um tema",
        texto: "Veja as linhas de pesquisa e converse com professores da área que mais interessa a você."
    },
    {
        titulo: "Procure um orientador",
        texto: "Todo projeto tem um professor responsável, que ajuda a definir o plano de trabalho."
    },
    {
        titulo: "Inscreva-se",
        texto: "Informe o projeto à coordenação de pesquisa no período do edital, ou mesmo durante o semestre, nos projetos voluntários."
    },
    {
        titulo: "Pesquise e apresente",
        texto: "Desenvolva o trabalho, acompanhe com o orientador e apresente os resultados em evento ou publicação."
    }
];

const PERGUNTAS = [
    {
        pergunta: "Preciso ter notas altas para fazer pesquisa?",
        resposta: "Não é regra. Os projetos olham mais o interesse e a dedicação. Alguns editais de bolsa, porém, pedem bom desempenho."
    },
    {
        pergunta: "Posso começar no primeiro semestre?",
        resposta: "Pode. Alguns projetos aceitam calouros como voluntários, e é uma boa forma de conhecer o ambiente científico."
    },
    {
        pergunta: "A pesquisa vale horas complementares?",
        resposta: "Sim. A participação comprovada entra na categoria Pesquisa das atividades complementares, até 60 horas."
    },
    {
        pergunta: "Como proponho um projeto meu?",
        resposta: "Converse com um professor da área, escreva uma proposta curta e envie à coordenação de pesquisa para avaliação."
    },
    {
        pergunta: "Posso pesquisar com outra universidade?",
        resposta: "Sim. Projetos em rede com instituições parceiras são incentivados, e o núcleo de internacionalização apoia essas parcerias."
    }
];

// --- PÁGINA INSTITUCIONAL "PESQUISA": LINHAS, ESTRUTURA, PROGRAMAS, COMO PARTICIPAR E PERGUNTAS ---
export default function PesquisaPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Pesquisa</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Pesquisa</h1>
                    <p className="site-pagina-hero-lead">
                        Perguntar, investigar e descobrir. A pesquisa na UniAura une professores e alunos em busca de
                        soluções para problemas reais da região e do país.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{LINHAS.length}</strong>
                            <span>grandes linhas de pesquisa</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Desde o 1º ano</strong>
                            <span>alunos podem participar de projetos</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>até 60 h</strong>
                            <span>contam como atividades complementares</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- LINHAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Onde pesquisamos</span>
                        <h2>Linhas de pesquisa</h2>
                        <p className="muted">Seis grandes áreas, com foco em temas que importam para a nossa realidade.</p>
                    </div>

                    <div className="site-cards">
                        {LINHAS.map((linha) => (
                            <article key={linha.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={linha.icone} />
                                </span>
                                <h3>{linha.titulo}</h3>
                                <p className="muted">{linha.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- ESTRUTURA --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Estrutura</span>
                        <h2>O que sustenta a pesquisa</h2>
                    </div>

                    <div className="site-cards">
                        {ESTRUTURA.map((item) => (
                            <article key={item.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={item.icone} />
                                </span>
                                <h3>{item.titulo}</h3>
                                <p className="muted">{item.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- PROGRAMAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Programas</span>
                        <h2>Formas de participar da pesquisa</h2>
                    </div>

                    <div className="ua-extensao__projetos">
                        {PROGRAMAS.map((programa) => (
                            <article key={programa.nome} className="site-card ua-card ua-extensao__projeto">
                                <h3>{programa.nome}</h3>
                                <p className="muted">{programa.texto}</p>
                                <span className="ua-extensao__horas"><i className="pi pi-calendar" aria-hidden="true" /> {programa.carga}</span>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">Programas e modalidades ilustrativos, a serem confirmados pela coordenação de pesquisa.</p>
                </div>
            </section>

            {/* --- COMO PARTICIPAR --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como participar</span>
                        <h2>Do tema à apresentação</h2>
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
                    <h2>Tem uma pergunta para investigar?</h2>
                    <p className="muted">Fale com a coordenação de pesquisa e descubra um projeto para chamar de seu.</p>
                    <Button label="Falar com a pesquisa" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
