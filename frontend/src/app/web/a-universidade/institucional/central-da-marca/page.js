"use client";

import { useState }     from "react";
import Link             from "next/link";
import { useRouter }    from "next/navigation";
import { Button }       from "primereact/button";
import { notificar }    from "@/lib/notificar";

// --- PALETA OFICIAL DA MARCA ---
const CORES = [
    { 
        nome: "Azul UniAura",  
        hex: "#1D4ED8", 
        uso: "Cor principal: botões, links e destaques." 
    },
    { 
        nome: "Azul claro",    
        hex: "#60A5FA", 
        uso: "Destaques no modo escuro e detalhes." 
    },
    { 
        nome: "Roxo",          
        
        hex: "#7C3AED", 
        uso: "Apoio e degradês, junto do azul." 
    },
    { 
        nome: "Grafite",       
        hex: "#142033", 
        uso: "Textos e fundos escuros." 
    },
    { 
        nome: "Cinza azulado", 
        hex: "#64748B", 
        uso: "Textos secundários e legendas." 
    },
    { 
        nome: "Branco gelo",   
        hex: "#F4F7FB", 
        uso: "Fundos claros." 
    }
];

// --- USOS CORRETOS ---
const USOS_CORRETOS = [
    "Usar a marca sobre fundos claros ou escuros com bom contraste.",
    "Manter a proporção original ao ampliar ou reduzir.",
    "Deixar um espaço livre ao redor do logotipo, no mínimo a altura da letra \"U\".",
    "Usar a versão de uma cor só quando o fundo for uma foto ou um padrão."
];

// --- USOS INCORRETOS ---
const USOS_INCORRETOS = [
    "Esticar, girar ou distorcer o logotipo.",
    "Trocar as cores da marca por outras fora da paleta.",
    "Colocar sombras, contornos ou efeitos sobre o logotipo.",
    "Aplicar o logotipo sobre fundos que dificultem a leitura."
];

// --- TIPOGRAFIA ---
const FONTES = [
    {
        nome: "Títulos",
        exemplo: "Universidade Aura de Xique Xique",
        detalhe: "Fonte sem serifa, em negrito, com espaçamento levemente fechado."
    },
    {
        nome: "Textos",
        exemplo: "Gestão acadêmica integrada em um só lugar.",
        detalhe: "Fonte sem serifa, em peso regular, com bom espaço entre as linhas."
    }
];

// --- PERGUNTAS FREQUENTES ---
const PERGUNTAS = [
    {
        pergunta: "Posso usar a marca da UniAura no meu trabalho?",
        resposta: "Em trabalhos acadêmicos e eventos da universidade, sim, respeitando as orientações desta página. Para uso comercial, peça autorização à secretaria."
    },
    {
        pergunta: "Onde consigo os arquivos do logotipo?",
        resposta: "Os arquivos em alta resolução são enviados pela secretaria mediante solicitação, para garantir que você use a versão atual."
    },
    {
        pergunta: "Posso mudar as cores do logotipo?",
        resposta: "Não. Use somente as versões coloridas, em uma cor ou em branco e preto, sempre dentro da paleta oficial."
    },
    {
        pergunta: "Como pedir aprovação de uma peça com a marca?",
        resposta: "Envie o material pelo canal de contato com o assunto \"Marca\". A resposta costuma chegar em até cinco dias úteis."
    }
];

// --- PÁGINA INSTITUCIONAL "CENTRAL DA MARCA" ---
export default function CentralDaMarcaPage() {
    const router = useRouter();
    const [copiada, setCopiada] = useState("");

    // --- COPIA O CÓDIGO DA COR PARA A ÁREA DE TRANSFERÊNCIA ---
    const copiar = async (hex) => {
        try {
            await navigator.clipboard.writeText(hex);
            setCopiada(hex);
            notificar(`Cor ${hex} copiada.`, "success");
            setTimeout(() => setCopiada(""), 1500);
        } catch {
            notificar("Não foi possível copiar. Selecione o código e copie manualmente.", "warning");
        }
    };

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Central da Marca</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Central da Marca</h1>
                    <p className="site-pagina-hero-lead">
                        Tudo o que você precisa para usar a marca UniAura do jeito certo: logotipo, cores, tipografia
                        e boas práticas.
                    </p>
                </div>
            </section>

            {/* --- LOGOTIPO --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Logotipo</span>
                        <h2>A assinatura da universidade</h2>
                        <p className="muted">O logotipo reúne o símbolo e o nome. Ele aparece em duas versões, para fundos claros e escuros.</p>
                    </div>

                    <div className="ua-marca__logos">
                        <div className="ua-marca__logo ua-marca__logo--claro">
                            <span className="ua-marca__simbolo" aria-hidden="true">
                                <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="currentColor"
                                        strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                                    <path d="M3 21h18"></path>
                                    <path d="M5 21V10"></path>
                                    <path d="M19 21V10"></path>
                                    <path d="M9 21v-6h6v6"></path>
                                    <path d="m3 10 9-7 9 7"></path>
                                </svg>
                            </span>
                            <span className="ua-marca__nome">
                                <strong>Universidade Aura</strong>
                                <small>de Xique Xique</small>
                            </span>
                            <span className="ua-marca__rotulo">Para fundos claros</span>
                        </div>

                        <div className="ua-marca__logo ua-marca__logo--escuro">
                            <span className="ua-marca__simbolo" aria-hidden="true">
                                <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="currentColor"
                                        strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                                    <path d="M3 21h18"></path>
                                    <path d="M5 21V10"></path>
                                    <path d="M19 21V10"></path>
                                    <path d="M9 21v-6h6v6"></path>
                                    <path d="m3 10 9-7 9 7"></path>
                                </svg>
                            </span>
                            <span className="ua-marca__nome">
                                <strong>Universidade Aura</strong>
                                <small>de Xique Xique</small>
                            </span>
                            <span className="ua-marca__rotulo">Para fundos escuros</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- CORES --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Cores</span>
                        <h2>Paleta oficial</h2>
                        <p className="muted">Clique em uma cor para copiar o código.</p>
                    </div>

                    <div className="ua-marca__cores">
                        {CORES.map((cor) => (
                            <button key={cor.hex} type="button" className="site-card ua-card ua-marca__cor" onClick={() => copiar(cor.hex)}
                                    aria-label={`Copiar a cor ${cor.nome}, ${cor.hex}`}>
                                <span className="amostra" style={{ background: cor.hex }} aria-hidden="true" />
                                <strong>{cor.nome}</strong>
                                <code>{copiada === cor.hex ? "Copiado!" : cor.hex}</code>
                                <small className="muted">{cor.uso}</small>
                            </button>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- TIPOGRAFIA --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Tipografia</span>
                        <h2>Como a marca escreve</h2>
                    </div>

                    <div className="site-cards ua-marca__duas-colunas">
                        {FONTES.map((fonte) => (
                            <article key={fonte.nome} className="site-card ua-card">
                                <small className="muted">{fonte.nome}</small>
                                <p className={fonte.nome === "Títulos" ? "ua-marca__exemplo-titulo" : "ua-marca__exemplo-texto"}>{fonte.exemplo}</p>
                                <p className="muted">{fonte.detalhe}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- BOAS PRÁTICAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Boas práticas</span>
                        <h2>Faça e não faça</h2>
                    </div>

                    <div className="site-cards ua-marca__duas-colunas">
                        <article className="site-card ua-card ua-marca__pratica ua-marca__pratica--certo">
                            <h3><i className="pi pi-check-circle" aria-hidden="true" /> Faça</h3>
                            <ul>
                                {USOS_CORRETOS.map((uso) => <li key={uso}>{uso}</li>)}
                            </ul>
                        </article>

                        <article className="site-card ua-card ua-marca__pratica ua-marca__pratica--errado">
                            <h3><i className="pi pi-times-circle" aria-hidden="true" /> Não faça</h3>
                            <ul>
                                {USOS_INCORRETOS.map((uso) => <li key={uso}>{uso}</li>)}
                            </ul>
                        </article>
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
                    <h2>Precisa dos arquivos do logotipo?</h2>
                    <p className="muted">Peça à secretaria as versões em alta resolução ou a aprovação de uma peça.</p>
                    <Button 
                        label="Solicitar materiais" 
                        size="large" 
                        onClick={() => router.push("/web/contato")} 
                    />
                </div>
            </section>
        </>
    );
}
