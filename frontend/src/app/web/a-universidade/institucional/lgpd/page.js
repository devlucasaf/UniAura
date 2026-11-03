"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

// --- DIREITOS DO TITULAR (ART. 18 DA LEI 13.709/2018) ---
const DIREITOS = [
    {
        titulo: "Confirmação e acesso",
        icone: "pi pi-eye",
        texto: "Saber se a universidade trata os seus dados e receber uma cópia deles."
    },
    {
        titulo: "Correção",
        icone: "pi pi-pencil",
        texto: "Pedir que dados incompletos, errados ou desatualizados sejam corrigidos."
    },
    {
        titulo: "Anonimização, bloqueio ou eliminação",
        icone: "pi pi-eye-slash",
        texto: "Pedir o tratamento especial de dados desnecessários, excessivos ou tratados fora da lei."
    },
    {
        titulo: "Portabilidade",
        icone: "pi pi-download",
        texto: "Pedir os seus dados em formato que permita levá-los a outro serviço."
    },
    {
        titulo: "Informação sobre o compartilhamento",
        icone: "pi pi-share-alt",
        texto: "Saber com quais órgãos ou empresas os seus dados são compartilhados."
    },
    {
        titulo: "Revogação do consentimento",
        icone: "pi pi-ban",
        texto: "Retirar uma autorização dada antes, sabendo as consequências de não consentir."
    }
];

const DADOS = [
    {
        titulo: "Cadastro",
        texto: "Nome, e-mail, CPF, telefone, data de nascimento e endereço, usados para identificar você e manter o seu vínculo com a universidade."
    },
    {
        titulo: "Vida acadêmica",
        texto: "Matrícula, disciplinas, notas, frequência, documentos e atividades, usados na gestão do curso e na emissão de certificados."
    },
    {
        titulo: "Financeiro",
        texto: "Mensalidades e pagamentos. Do cartão, só os quatro últimos dígitos ficam guardados."
    },
    {
        titulo: "Dados sensíveis",
        texto: "Informações de saúde ou necessidades especiais, tratadas só quando necessárias para o apoio ao estudante e com cuidado redobrado."
    }
];

const COMPROMISSOS = [
    "Coletar apenas os dados necessários para cada finalidade.",
    "Guardar as senhas de forma protegida, nunca em texto aberto.",
    "Registrar quem acessa e altera informações importantes.",
    "Compartilhar dados somente quando a lei exigir ou com a sua autorização.",
    "Avisar você e a autoridade competente em caso de incidente de segurança."
];

const PERGUNTAS = [
    {
        pergunta: "O que é a LGPD?",
        resposta: "É a Lei Geral de Proteção de Dados (Lei nº 13.709/2018), que define como empresas e instituições devem coletar, usar e proteger os dados pessoais."
    },
    {
        pergunta: "Como peço uma cópia dos meus dados?",
        resposta: "No Portal do Aluno, o ícone de perfil dá acesso aos seus dados pessoais, e a universidade também pode fornecer a exportação completa mediante solicitação ao encarregado."
    },
    {
        pergunta: "Em quanto tempo a universidade responde?",
        resposta: "A resposta deve ser dada em prazo razoável, em regra de até 15 dias a partir do pedido, conforme a lei."
    },
    {
        pergunta: "Por quanto tempo os dados são guardados?",
        resposta: "Pelo tempo necessário para a finalidade e para cumprir obrigações legais. Registros acadêmicos, por exemplo, precisam ser mantidos para a emissão de diplomas e históricos."
    },
    {
        pergunta: "Quem é o encarregado de dados?",
        resposta: "É a pessoa que atende os titulares e conversa com a Autoridade Nacional de Proteção de Dados. O contato é divulgado nesta página e no canal de contato do site."
    }
];

// --- PÁGINA INSTITUCIONAL "LGPD": DIREITOS DO TITULAR, DADOS TRATADOS, COMPROMISSOS E PERGUNTAS ---
export default function LgpdPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">LGPD</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>LGPD: proteção dos seus dados</h1>
                    <p className="site-pagina-hero-lead">
                        A UniAura trata os dados pessoais de alunos, professores e funcionários com transparência e
                        segurança, como manda a Lei Geral de Proteção de Dados.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{DIREITOS.length}</strong>
                            <span>direitos principais do titular dos dados</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Lei 13.709</strong>
                            <span>de 2018, a base de tudo o que fazemos</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Gratuito</strong>
                            <span>exercer os seus direitos não tem custo</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- DIREITOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Seus direitos</span>
                        <h2>O que você pode pedir</h2>
                        <p className="muted">Os dados são seus. Você pode exercer estes direitos a qualquer momento.</p>
                    </div>

                    <div className="site-cards">
                        {DIREITOS.map((direito) => (
                            <article key={direito.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={direito.icone} />
                                </span>
                                <h3>{direito.titulo}</h3>
                                <p className="muted">{direito.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- DADOS TRATADOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Transparência</span>
                        <h2>Quais dados tratamos</h2>
                    </div>

                    <div className="ua-extensao__projetos">
                        {DADOS.map((dado) => (
                            <article key={dado.titulo} className="site-card ua-card ua-extensao__projeto">
                                <h3>{dado.titulo}</h3>
                                <p className="muted">{dado.texto}</p>
                            </article>
                        ))}
                    </div>

                    <p className="muted ua-autoavaliacao__aviso">
                        Veja todos os detalhes na <Link href="/web/a-universidade/institucional/politica-de-privacidade" className="ua-link-destaque">política de privacidade</Link>.
                    </p>
                </div>
            </section>

            {/* --- COMPROMISSOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Nosso compromisso</span>
                        <h2>Como cuidamos dos seus dados</h2>
                    </div>

                    <div className="site-card ua-card ua-lgpd__compromissos">
                        <ul>
                            {COMPROMISSOS.map((compromisso) => (
                                <li key={compromisso}>
                                    <i className="pi pi-check-circle" aria-hidden="true" />
                                    <span>{compromisso}</span>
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
                    <h2>Quer exercer um direito?</h2>
                    <p className="muted">Envie o seu pedido ao encarregado de dados pelo canal de contato.</p>
                    <Button label="Falar com o encarregado" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
