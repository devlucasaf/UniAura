"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const FRENTES = [
    {
        titulo: "Acolhimento",
        icone: "pi pi-heart",
        texto: "Uma escuta atenta e sem julgamento para quem está com dificuldades pessoais, familiares ou de adaptação."
    },
    {
        titulo: "Apoio pedagógico",
        icone: "pi pi-book",
        texto: "Orientação de estudos, organização do tempo e planos para recuperar o ritmo em disciplinas difíceis."
    },
    {
        titulo: "Apoio psicossocial",
        icone: "pi pi-comments",
        texto: "Atendimento de psicologia e serviço social, com encaminhamento à rede de saúde quando necessário."
    },
    {
        titulo: "Acessibilidade e inclusão",
        icone: "pi pi-users",
        texto: "Adaptações de provas, materiais e espaços para estudantes com deficiência, transtornos ou necessidades específicas."
    },
    {
        titulo: "Permanência estudantil",
        icone: "pi pi-shield",
        texto: "Informações sobre bolsas, auxílios e programas para que a dificuldade financeira não interrompa o curso."
    },
    {
        titulo: "Apoio aos professores",
        icone: "pi pi-user",
        texto: "Orientação para lidar com situações de sala de aula e para acompanhar alunos que precisam de atenção."
    }
];

const SITUACOES = [
    "Dificuldade de adaptação ao ambiente universitário.",
    "Ansiedade, desânimo ou sobrecarga com os estudos.",
    "Queda no rendimento ou risco de reprovação.",
    "Necessidade de adaptação por deficiência, transtorno ou condição de saúde.",
    "Problemas financeiros que ameaçam a continuidade do curso.",
    "Situações de preconceito, assédio ou discriminação."
];

const ETAPAS = [
    {
        titulo: "Procure o núcleo",
        texto: "Por conta própria, indicado por um professor ou pela coordenação. Também é possível pedir pelo canal de contato."
    },
    {
        titulo: "Acolhimento inicial",
        texto: "Uma primeira conversa para entender o que está acontecendo e o que você precisa."
    },
    {
        titulo: "Plano de apoio",
        texto: "A equipe monta, junto com você, as ações de apoio: estudos, adaptações e encaminhamentos."
    },
    {
        titulo: "Acompanhamento",
        texto: "Encontros periódicos para ver o que está funcionando e ajustar o plano quando for preciso."
    }
];

const PRINCIPIOS = [
    {
        titulo: "Sigilo",
        texto: "O que você conta fica entre você e a equipe, e só é compartilhado com a sua autorização ou quando a lei exigir."
    },
    {
        titulo: "Respeito",
        texto: "Ninguém é julgado. O apoio considera a sua história e o seu ritmo."
    },
    {
        titulo: "Gratuidade",
        texto: "Os atendimentos do núcleo são oferecidos a todos os estudantes sem custo."
    }
];

const PERGUNTAS = [
    {
        pergunta: "Preciso ter um problema grave para procurar o núcleo?",
        resposta: "Não. Pedir ajuda cedo costuma evitar que a situação piore. Qualquer estudante pode conversar com a equipe."
    },
    {
        pergunta: "Meus professores ficam sabendo do que eu converso?",
        resposta: "Não. A equipe só comunica ao professor o que for necessário, como uma adaptação de prova, e apenas com a sua autorização."
    },
    {
        pergunta: "O núcleo substitui o tratamento psicológico?",
        resposta: "Não. O núcleo oferece acolhimento e orientação e, quando necessário, encaminha para atendimento especializado na rede de saúde."
    },
    {
        pergunta: "Como peço uma adaptação de prova ou de material?",
        resposta: "Converse com o núcleo apresentando, se tiver, laudo ou relatório. A equipe define as adaptações e comunica os professores."
    },
    {
        pergunta: "Estou com pensamentos de me machucar. O que faço?",
        resposta: "Procure ajuda agora. Ligue para o CVV no 188 (24 horas, gratuito) ou vá ao serviço de urgência mais próximo. Depois, conte com o núcleo para o acompanhamento."
    }
];

// --- PÁGINA INSTITUCIONAL "NÚCLEO DE ACOLHIMENTO ACADÊMICO" ---
export default function NucleoDeAcolhimentoPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Núcleo de Acolhimento Acadêmico</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Núcleo de Acolhimento Acadêmico</h1>
                    <p className="site-pagina-hero-lead">
                        Ninguém precisa passar pela universidade sozinho. O núcleo acolhe, orienta e apoia alunos e
                        professores, com sigilo, respeito e foco em cada pessoa.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{FRENTES.length}</strong>
                            <span>frentes de apoio</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Sigiloso</strong>
                            <span>e sem julgamento</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Gratuito</strong>
                            <span>para todos os estudantes</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- FRENTES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como ajudamos</span>
                        <h2>Seis frentes de apoio</h2>
                        <p className="muted">Do acolhimento à permanência no curso.</p>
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

            {/* --- QUANDO PROCURAR --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Quando procurar</span>
                        <h2>Algumas situações em que podemos ajudar</h2>
                    </div>

                    <div className="site-card ua-card ua-lgpd__compromissos">
                        <ul>
                            {SITUACOES.map((situacao) => (
                                <li key={situacao}>
                                    <i className="pi pi-check-circle" aria-hidden="true" />
                                    <span>{situacao}</span>
                                </li>
                            ))}
                        </ul>
                    </div>
                </div>
            </section>

            {/* --- ETAPAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Do primeiro contato ao acompanhamento</h2>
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

            {/* --- PRINCÍPIOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Nosso jeito</span>
                        <h2>Princípios do atendimento</h2>
                    </div>

                    <div className="site-cards">
                        {PRINCIPIOS.map((principio) => (
                            <article key={principio.titulo} className="site-card ua-card">
                                <h3>{principio.titulo}</h3>
                                <p className="muted">{principio.texto}</p>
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
                    <h2>Precisa conversar?</h2>
                    <p className="muted">Fale com o núcleo. O primeiro passo é o mais difícil, e a gente está aqui para dar com você.</p>
                    <Button label="Falar com o núcleo" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
