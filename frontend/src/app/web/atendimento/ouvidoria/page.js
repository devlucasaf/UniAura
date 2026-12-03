"use client";

import Link                                 from "next/link";
import { useRouter }                        from "next/navigation";
import { useState }                         from "react";
import { Button }                           from "primereact/button";
import { Dropdown }                         from "primereact/dropdown";
import { InputText }                        from "primereact/inputtext";
import { InputTextarea }                    from "primereact/inputtextarea";
import { Message }                          from "primereact/message";
import { registrarManifestacaoPublica }     from "@/app/remotes/uniaura/ouvidoria/registrarManifestacaoPublicaRemote";
import { mascararCpf, mascararTelefone }    from "@/lib/mascaras";
import AcompanharManifestacao               from "@/components/web/AcompanharManifestacao";

/// --- DADOS DA PÁGINA ---
const TIPOS = [
    {
        titulo: "Elogio",
        icone: "pi pi-thumbs-up",
        texto: "Reconheça um bom atendimento, um professor ou uma iniciativa da universidade."
    },
    {
        titulo: "Sugestão",
        icone: "pi pi-comment",
        texto: "Proponha melhorias em serviços, processos, espaços ou atividades."
    },
    {
        titulo: "Reclamação",
        icone: "pi pi-exclamation-circle",
        texto: "Relate um problema com um serviço ou atendimento que não funcionou como deveria."
    },
    {
        titulo: "Solicitação",
        icone: "pi pi-inbox",
        texto: "Peça uma providência ou uma informação que não conseguiu em outro canal."
    },
    {
        titulo: "Denúncia",
        icone: "pi pi-shield",
        texto: "Informe irregularidades, assédio, discriminação ou descumprimento de normas, com sigilo."
    }
];

/// --- TIPOS DE MANIFESTAÇÃO, ETAPAS, COMPROMISSOS E PERGUNTAS FREQUENTES ---
const OPCOES_TIPO = [
    { 
        label: "Elogio",       
        value: "ELOGIO" 
    },
    { 
        label: "Sugestão",     
        value: "SUGESTAO"
    },
    { 
        label: "Reclamação",   
        value: "RECLAMACAO" 
    },
    { 
        label: "Solicitação",  
        value: "SOLICITACAO" 
    },
    { 
        label: "Denúncia",     
        value: "DENUNCIA" 
    }
];

const LIMITE_MENSAGEM = 20000;

const FORMULARIO_VAZIO = { 
    nome: "", 
    cpf: "", 
    email: "", 
    telefone: "", 
    tipo: null, 
    mensagem: "" 
};

// --- ETAPAS DO PROCESSO DE MANIFESTAÇÃO ---
const ETAPAS = [
    {
        titulo: "Registro",
        texto: "Você descreve a situação e recebe um número de protocolo para acompanhar."
    },
    {
        titulo: "Análise",
        texto: "A ouvidoria confere os fatos e encaminha à área responsável."
    },
    {
        titulo: "Resposta",
        texto: "A área apura e a ouvidoria envia a resposta, com os encaminhamentos."
    },
    {
        titulo: "Encerramento",
        texto: "O caso é encerrado, e a universidade usa o que aprendeu para melhorar."
    }
];

/// --- COMPROMISSOS DA OUVIDORIA ---
const COMPROMISSOS = [
    "Sigilo da identidade em denúncias, quando solicitado.",
    "Protocolo para acompanhar cada manifestação.",
    "Resposta dentro do prazo informado no registro.",
    "Proteção contra retaliação para quem registra uma manifestação.",
    "Tratamento dos dados conforme a LGPD."
];

/// --- PERGUNTAS FREQUENTES ---
const PERGUNTAS = [
    {
        pergunta: "Preciso me identificar para registrar uma manifestação?",
        resposta: "Sim. O formulário pede nome, CPF, e-mail e telefone, para que a ouvidoria possa responder. Em denúncias, a sua identidade é mantida em sigilo."
    },
    {
        pergunta: "Em quanto tempo recebo a resposta?",
        resposta: "O prazo é informado no momento do registro, junto ao número de protocolo. Casos mais complexos podem pedir mais tempo, e você é avisado."
    },
    {
        pergunta: "Como acompanho o andamento?",
        resposta: "Pelo número de protocolo, que você recebe ao enviar a manifestação. A resposta chega ao e-mail informado."
    },
    {
        pergunta: "Qual a diferença entre ouvidoria e fale conosco?",
        resposta: "O fale conosco tira dúvidas e faz pedidos do dia a dia. A ouvidoria trata de manifestações formais, como reclamações e denúncias, quando os canais comuns não resolveram."
    },
    {
        pergunta: "A ouvidoria resolve o problema?",
        resposta: "Ela encaminha, cobra e acompanha a solução com a área responsável, de forma independente, mas a decisão final cabe a quem tem a competência sobre o assunto."
    }
];

// --- PÁGINA DE ATENDIMENTO "OUVIDORIA" ---
export default function OuvidoriaPage() {
    const router = useRouter();

    const [formulario, setFormulario] = useState(FORMULARIO_VAZIO);
    const [enviando,   setEnviando]   = useState(false);
    const [erro,       setErro]       = useState("");
    const [erros,      setErros]      = useState({});
    const [protocolo,  setProtocolo]  = useState("");

    function alterar(campo, valor) {
        setFormulario((atual) => ({ ...atual, [campo]: valor }));
        setErros((atual) => ({ ...atual, [campo]: "" }));
    }

    // --- VALIDA NO NAVEGADOR; O SERVIDOR VALIDA DE NOVO ---
    function validar() {
        const problemas = {};

        if (!formulario.nome.trim()) {
            problemas.nome = "Informe o seu nome.";
        }

        if (!formulario.cpf.trim()) {
            problemas.cpf = "Informe o CPF.";
        } else if (formulario.cpf.replace(/\D/g, "").length !== 11) {
            problemas.cpf = "Informe o CPF completo.";
        }

        if (!formulario.email.trim()) {
            problemas.email = "Informe o e-mail.";
        } else if (!/^\S+@\S+\.\S+$/.test(formulario.email.trim())) {
            problemas.email = "Informe um e-mail válido.";
        }

        const digitosTelefone = formulario.telefone.replace(/\D/g, "");
        if (!formulario.telefone.trim()) {
            problemas.telefone = "Informe o telefone.";
        } else if (digitosTelefone.length < 10 || digitosTelefone.length > 11) {
            problemas.telefone = "Informe o telefone com DDD.";
        }

        if (!formulario.tipo) {
            problemas.tipo = "Escolha o tipo de manifestação.";
        }

        if (!formulario.mensagem.trim()) {
            problemas.mensagem = "Escreva a mensagem.";
        } else if (formulario.mensagem.trim().length < 10) {
            problemas.mensagem = "A mensagem precisa ter pelo menos 10 caracteres.";
        }

        return problemas;
    }

    async function enviar(evento) {
        evento.preventDefault();
        setErro("");

        const problemas = validar();
        setErros(problemas);
        if (Object.keys(problemas).length > 0) {
            return;
        }

        setEnviando(true);
        try {
            const retorno = await registrarManifestacaoPublica({
                nome: formulario.nome.trim(),
                cpf: formulario.cpf.replace(/\D/g, ""),
                email: formulario.email.trim(),
                telefone: formulario.telefone.replace(/\D/g, ""),
                tipo: formulario.tipo,
                mensagem: formulario.mensagem.trim()
            });
            setProtocolo(retorno.protocolo);
            setFormulario(FORMULARIO_VAZIO);
        } catch (e) {
            setErro(e.message || "Não foi possível registrar a manifestação.");
        } finally {
            setEnviando(false);
        }
    }

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Atendimento</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Ouvidoria</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Atendimento</span>
                    <h1>Ouvidoria</h1>
                    <p className="site-pagina-hero-lead">
                        Um canal independente para você elogiar, sugerir, reclamar, pedir providências ou denunciar,
                        com protocolo, sigilo e resposta.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>{TIPOS.length}</strong>
                            <span>tipos de manifestação</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Protocolo</strong>
                            <span>para acompanhar cada caso</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Sigilo</strong>
                            <span>garantido nas denúncias</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- TIPOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">O que você pode registrar</span>
                        <h2>Tipos de manifestação</h2>
                    </div>

                    <div className="site-cards">
                        {TIPOS.map((tipo) => (
                            <article key={tipo.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={tipo.icone} />
                                </span>
                                <h3>{tipo.titulo}</h3>
                                <p className="muted">{tipo.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- COMO REGISTRAR --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Como funciona</span>
                        <h2>Do registro ao encerramento</h2>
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

                    <div className="site-cta-final ua-ouvidoria__registrar">
                        <p className="muted">Quer acompanhar pelo login? Entre no portal.</p>
                        <Button 
                            label="Entrar" 
                            icon="pi pi-sign-in" 
                            outlined 
                            onClick={() => router.push("/seguranca/login")} 
                        />
                    </div>
                </div>
            </section>

            {/* --- FORMULÁRIO --- */}
            <section className="site-section" id="registrar">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Registre agora</span>
                        <h2>Abrir uma manifestação</h2>
                    </div>

                    <div className="site-card ua-card ua-ouvidoria__form-card">
                        {protocolo ? (
                            <div className="ua-ouvidoria__sucesso" role="status">
                                <i className="pi pi-check-circle" aria-hidden="true" />
                                <h3>Manifestação registrada</h3>
                                <p className="muted">Guarde o número do seu protocolo:</p>
                                <strong className="ua-ouvidoria__protocolo">{protocolo}</strong>
                                <Button 
                                    label="Registrar outra" 
                                    icon="pi pi-plus" 
                                    outlined 
                                    onClick={() => setProtocolo("")} 
                                />
                            </div>
                        ) : (
                            <form className="ua-ouvidoria__form" onSubmit={enviar} noValidate>
                                <div className="ua-ouvidoria__campo ua-ouvidoria__campo--largo">
                                    <label htmlFor="ouv-nome">Nome <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                                    <InputText 
                                        id="ouv-nome" 
                                        className={erros.nome ? "p-invalid" : ""} 
                                        value={formulario.nome} 
                                        maxLength={150}
                                        onChange={(e) => alterar("nome", e.target.value)} 
                                    />
                                    {erros.nome && <small className="ua-erro-campo">{erros.nome}</small>}
                                </div>

                                <div className="ua-ouvidoria__campo">
                                    <label htmlFor="ouv-cpf">CPF <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                                    <InputText 
                                        id="ouv-cpf" 
                                        className={erros.cpf ? "p-invalid" : ""} 
                                        value={formulario.cpf} 
                                        inputMode="numeric" 
                                        placeholder="000.000.000-00"
                                        onChange={(e) => alterar("cpf", mascararCpf(e.target.value))} 
                                    />
                                    {erros.cpf && <small className="ua-erro-campo">{erros.cpf}</small>}
                                </div>

                                <div className="ua-ouvidoria__campo">
                                    <label htmlFor="ouv-telefone">Telefone <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                                    <InputText 
                                        id="ouv-telefone" 
                                        className={erros.telefone ? "p-invalid" : ""} 
                                        value={formulario.telefone} 
                                        inputMode="tel" 
                                        placeholder="(00) 00000-0000"
                                        onChange={(e) => alterar("telefone", mascararTelefone(e.target.value))} 
                                    />
                                    {erros.telefone && <small className="ua-erro-campo">{erros.telefone}</small>}
                                </div>

                                <div className="ua-ouvidoria__campo">
                                    <label htmlFor="ouv-email">E-mail <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                                    <InputText 
                                        id="ouv-email" 
                                        type="email" 
                                        className={erros.email ? "p-invalid" : ""} 
                                        value={formulario.email} 
                                        maxLength={150}
                                        onChange={(e) => alterar("email", e.target.value)} 
                                    />
                                    {erros.email && <small className="ua-erro-campo">{erros.email}</small>}
                                </div>

                                <div className="ua-ouvidoria__campo">
                                    <label htmlFor="ouv-tipo">Tipo de manifestação <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                                    <Dropdown 
                                        inputId="ouv-tipo" 
                                        invalid={!!erros.tipo} 
                                        className={erros.tipo ? "p-invalid" : ""} 
                                        value={formulario.tipo} 
                                        options={OPCOES_TIPO} 
                                        placeholder="Selecione"
                                        onChange={(e) => alterar("tipo", e.value)} 
                                    />
                                    {erros.tipo && <small className="ua-erro-campo">{erros.tipo}</small>}
                                </div>

                                <div className="ua-ouvidoria__campo ua-ouvidoria__campo--largo">
                                    <label htmlFor="ouv-mensagem">Mensagem <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                                    <InputTextarea 
                                        id="ouv-mensagem" 
                                        rows={8} 
                                        className={erros.mensagem ? "p-invalid" : ""} 
                                        value={formulario.mensagem} 
                                        maxLength={LIMITE_MENSAGEM}
                                        onChange={(e) => alterar("mensagem", e.target.value)} 
                                    />
                                    {erros.mensagem && <small className="ua-erro-campo">{erros.mensagem}</small>}
                                    <small className="muted ua-ouvidoria__contador">
                                        {formulario.mensagem.length} / {LIMITE_MENSAGEM} caracteres
                                    </small>
                                </div>

                                {erro && <Message severity="error" text={erro} className="ua-ouvidoria__campo--largo" />}

                                <div className="ua-ouvidoria__campo--largo">
                                    <Button 
                                        type="submit" 
                                        label="Enviar manifestação" 
                                        icon="pi pi-send" 
                                        loading={enviando} 
                                    />
                                </div>
                            </form>
                        )}
                    </div>
                </div>
            </section>

            {/* --- ACOMPANHAMENTO POR PROTOCOLO E CPF --- */}
            <AcompanharManifestacao />

            {/* --- COMPROMISSOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Nosso compromisso</span>
                        <h2>O que você pode esperar</h2>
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
                    <h2>Só quer tirar uma dúvida?</h2>
                    <p className="muted">Para perguntas do dia a dia, use o Fale conosco.</p>
                    <Button 
                        label="Ir para o Fale conosco" 
                        size="large" 
                        onClick={() => router.push("/web/contato")} 
                    />
                </div>
            </section>
        </>
    );
}
