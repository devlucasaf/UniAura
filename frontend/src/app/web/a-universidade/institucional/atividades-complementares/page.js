"use client";

import Link                             from "next/link";
import { useRouter }                    from "next/navigation";
import { Button }                       from "primereact/button";
import SimuladorDeHoras                 from "@/components/web/SimuladorDeHoras";
import { CATEGORIAS, HORAS_EXIGIDAS }   from "@/data/atividadesComplementares";

// --- PASSO A PASSO ---
const PASSOS = [
    {
        titulo: "Escolha a atividade",
        texto: "Cursos, monitoria, iniciação científica, projetos de extensão, eventos, ações culturais e voluntariado valem horas."
    },
    {
        titulo: "Guarde o comprovante",
        texto: "Certificado, declaração ou relatório assinado, com o nome da atividade, a data e a carga horária."
    },
    {
        titulo: "Registre no portal",
        texto: "No Portal do Aluno, em Acadêmico → Atividades complementares, informe a categoria e as horas."
    },
    {
        titulo: "Aguarde a validação",
        texto: "A secretaria confere o comprovante e confirma as horas aproveitadas, respeitando o limite de cada categoria."
    }
];

/// --- PERGUNTAS FREQUENTES ---
const PERGUNTAS = [
    {
        pergunta: "Quando posso começar a juntar horas?",
        resposta: "Desde o primeiro semestre. Atividades feitas antes do ingresso na universidade não são aproveitadas."
    },
    {
        pergunta: "Posso juntar todas as horas em uma categoria só?",
        resposta: "Não. Cada categoria tem um limite de horas aproveitadas, para que a formação seja diversificada. Veja os limites na tabela desta página."
    },
    {
        pergunta: "Atividades online contam?",
        resposta: "Sim, desde que o certificado informe a instituição, a carga horária e a data de conclusão."
    },
    {
        pergunta: "O que acontece se eu não completar as 140 horas?",
        resposta: "As horas são requisito para a colação de grau. Sem elas, o diploma não é liberado, por isso vale distribuir as atividades ao longo do curso."
    },
    {
        pergunta: "Onde tiro dúvidas?",
        resposta: "Na secretaria, pelo canal de contato do site, ou pessoalmente no atendimento ao aluno."
    }
];

// --- PÁGINA INSTITUCIONAL "ATIVIDADES COMPLEMENTARES" ---
export default function AtividadesComplementaresInstitucionalPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Atividades complementares</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Atividades complementares</h1>
                    <p className="site-pagina-hero-lead">
                        Aprender também acontece fora da sala de aula. Cumpra {HORAS_EXIGIDAS} horas em cursos, eventos,
                        projetos e ações para completar a sua formação.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{HORAS_EXIGIDAS} h</strong>
                            <span>exigidas em todos os cursos de graduação</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>{CATEGORIAS.length}</strong>
                            <span>categorias de atividade</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>1º sem.</strong>
                            <span>pode começar já no primeiro semestre</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- CATEGORIAS E LIMITES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">O que vale</span>
                        <h2>Categorias e limites de horas</h2>
                        <p className="muted">Cada categoria tem um limite de horas aproveitadas no total do curso.</p>
                    </div>

                    <div className="site-cards">
                        {CATEGORIAS.map((categoria) => (
                            <article key={categoria.id} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={categoria.icone} />
                                </span>
                                <h3>{categoria.nome}</h3>
                                <p className="muted">{categoria.descricao}</p>
                                <p className="ua-atividades__limite">Até <strong>{categoria.limite} h</strong> aproveitadas</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- PASSO A PASSO --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Do certificado às horas validadas</h2>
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

            {/* --- SIMULADOR --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Simulador</span>
                        <h2>Quantas horas você já garantiria?</h2>
                        <p className="muted">Informe as horas de cada categoria e veja quanto seria aproveitado e quanto falta.</p>
                    </div>

                    <SimuladorDeHoras />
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
                    <h2>Já é aluno da UniAura?</h2>
                    <p className="muted">Acompanhe o seu progresso e registre as atividades no Portal do Aluno.</p>
                    <Button 
                        label="Abrir o Portal do Aluno" 
                        size="large" 
                        onClick={() => router.push("/portal-do-aluno/login")} 
                    />
                </div>
            </section>
        </>
    );
}
