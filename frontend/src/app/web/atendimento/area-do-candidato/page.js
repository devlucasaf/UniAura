"use client";

import Link             from "next/link";
import { useRouter }    from "next/navigation";
import { Button }       from "primereact/button";

// --- DADOS DA PÁGINA ---
const ETAPAS = [
    {
        titulo: "Escolha o curso",
        texto: "Conheça os cursos presenciais e EAD e veja qual combina com o seu objetivo."
    },
    {
        titulo: "Faça a inscrição",
        texto: "Preencha o formulário de matrícula com seus dados e o curso e o turno desejados."
    },
    {
        titulo: "Receba o seu acesso",
        texto: "Ao concluir, você recebe o número de matrícula (RA) e entra no Portal do Aluno com o e-mail e a senha cadastrados."
    },
    {
        titulo: "Envie os documentos",
        texto: "No portal, anexe os documentos pedidos para a secretaria conferir."
    },
    {
        titulo: "Acompanhe e comece",
        texto: "Acompanhe a análise e as orientações de início das aulas pelo Portal do Aluno."
    }
];

// --- DOCUMENTOS DE REFERÊNCIA ---
const DOCUMENTOS = [
    "Documento de identidade com foto e CPF.",
    "Certificado e histórico do ensino médio, ou documento equivalente.",
    "Comprovante de residência.",
    "Certidão de nascimento ou de casamento.",
    "Uma foto 3x4 recente, quando solicitada.",
    "Para menores de 18 anos, documento de um responsável."
];

// --- ATALHOS PARA AÇÕES IMPORTANTES ---
const ATALHOS = [
    {
        titulo: "Fazer a matrícula",
        icone: "pi pi-file-edit",
        texto: "Inscreva-se e crie o seu acesso ao Portal do Aluno.",
        rota: "/web/alunos/matriculas"
    },
    {
        titulo: "Entrar no Portal do Aluno",
        icone: "pi pi-sign-in",
        texto: "Já se inscreveu? Acompanhe os seus dados e documentos.",
        rota: "/portal-do-aluno/login"
    },
    {
        titulo: "Ver os cursos",
        icone: "pi pi-book",
        texto: "Veja a lista de cursos presenciais e a distância.",
        rota: "/web/cursos/graduacao-presencial"
    },
    {
        titulo: "Termos do processo seletivo",
        icone: "pi pi-list",
        texto: "Leia as regras de inscrição e de ingresso.",
        rota: "/web/alunos/termos-processo-seletivo"
    }
];

/// --- PERGUNTAS FREQUENTES ---
const PERGUNTAS = [
    {
        pergunta: "Como sei se a minha inscrição foi feita?",
        resposta: "Ao concluir o formulário, a tela mostra o seu número de matrícula (RA). Com ele e o e-mail institucional informado, você entra no Portal do Aluno."
    },
    {
        pergunta: "Esqueci a senha do Portal. E agora?",
        resposta: "Na tela de login, use \"Esqueci a senha\" e informe e-mail, CPF e data de nascimento para criar uma nova."
    },
    {
        pergunta: "Posso mudar de curso depois de me inscrever?",
        resposta: "Procure a secretaria. A troca depende da disponibilidade de vagas e das regras do processo seletivo."
    },
    {
        pergunta: "Os meus dados ficam seguros?",
        resposta: "Sim. Os dados são tratados conforme a LGPD, e a senha é guardada de forma protegida. Veja a política de privacidade."
    },
    {
        pergunta: "Onde tiro outras dúvidas?",
        resposta: "No Fale conosco, que leva a pergunta ao setor certo, ou pessoalmente na secretaria."
    }
];

// --- PÁGINA DE ATENDIMENTO "ÁREA DO CANDIDATO" ---
export default function AreaDoCandidatoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Atendimento</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Área do Candidato</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Atendimento</span>
                    <h1>Área do Candidato</h1>
                    <p className="site-pagina-hero-lead">
                        Tudo para quem quer estudar na UniAura: como se inscrever, quais documentos separar e onde
                        acompanhar cada passo.
                    </p>
                </div>
            </section>

            {/* --- ATALHOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Comece por aqui</span>
                        <h2>O que você quer fazer?</h2>
                    </div>

                    <div className="site-cards ua-relatorio__quatro">
                        {ATALHOS.map((atalho) => (
                            <Link key={atalho.rota} href={atalho.rota} className="site-card ua-card ua-instituicao__atalho">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={atalho.icone} />
                                </span>
                                <h3>{atalho.titulo}</h3>
                                <p className="muted">{atalho.texto}</p>
                                <span className="ua-instituicao__ver">Acessar <i className="pi pi-arrow-right" aria-hidden="true" /></span>
                            </Link>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- ETAPAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Passo a passo</span>
                        <h2>Da inscrição ao início das aulas</h2>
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

            {/* --- DOCUMENTOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Documentos</span>
                        <h2>O que separar</h2>
                        <p className="muted">Lista de referência. A secretaria confirma o que for exigido no seu caso.</p>
                    </div>

                    <div className="site-card ua-card ua-lgpd__compromissos">
                        <ul>
                            {DOCUMENTOS.map((documento) => (
                                <li key={documento}>
                                    <i className="pi pi-check-circle" aria-hidden="true" />
                                    <span>{documento}</span>
                                </li>
                            ))}
                        </ul>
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
                    <h2>Pronto para começar?</h2>
                    <p className="muted">Faça a sua matrícula agora e crie o seu acesso ao Portal do Aluno.</p>
                    <Button 
                        label="Fazer a matrícula" 
                        size="large" 
                        onClick={() => router.push("/web/alunos/matriculas")} 
                    />
                </div>
            </section>
        </>
    );
}
