"use client";

import { useState }                             from "react";
import { Button }                               from "primereact/button";
import { InputText }                            from "primereact/inputtext";
import { Message }                              from "primereact/message";
import { Tag }                                  from "primereact/tag";
import { consultarManifestacaoPorProtocolo }    from "@/app/remotes/uniaura/ouvidoria/consultarManifestacaoPorProtocoloRemote";
import { mascararCpf }                          from "@/lib/mascaras";

const STATUS = {
    ABERTA: {
        rotulo: "Aberta",
        severidade: "info"
    },
    EM_APURACAO: {
        rotulo: "Em apuração",
        severidade: "warning"
    },
    RESPONDIDA: {
        rotulo: "Respondida",
        severidade: "success"
    },
    ENCERRADA: {
        rotulo: "Encerrada",
        severidade: "secondary"
    },
    ARQUIVADA: {
        rotulo: "Arquivada",
        severidade: "secondary"
    }
};

const TIPOS = {
    ELOGIO: "Elogio",
    SUGESTAO: "Sugestão",
    RECLAMACAO: "Reclamação",
    SOLICITACAO: "Solicitação",
    DENUNCIA: "Denúncia"
};

const formatarData = (texto) => new Date(texto).toLocaleDateString("pt-BR");

// --- FORMATA A DATA E VIRA A DATA LOCAL ---
const formatarDia = (texto) => {
    const [ano, mes, dia] = texto.split("-").map(Number);
    return new Date(ano, mes - 1, dia).toLocaleDateString("pt-BR");
};

// --- FORMULÁRIO PÚBLICO PARA ACOMPANHAR UMA MANIFESTAÇÃO PELO PROTOCOLO E CPF ---
export default function AcompanharManifestacao() {
    const [protocolo,   setProtocolo]   = useState("");
    const [cpf,         setCpf]         = useState("");
    const [erros,       setErros]       = useState({});
    const [erro,        setErro]        = useState("");
    const [consultando, setConsultando] = useState(false);
    const [resultado,   setResultado]   = useState(null);

    const consultar = async (evento) => {
        evento.preventDefault();
        setErro("");
        setResultado(null);

        const problemas = {};

        if (!protocolo.trim()) {
            problemas.protocolo = "Informe o protocolo.";
        }

        if (!cpf.trim()) {
            problemas.cpf = "Informe o CPF.";
        } else if (cpf.replace(/\D/g, "").length !== 11) {
            problemas.cpf = "Informe o CPF completo.";
        }

        setErros(problemas);

        if (Object.keys(problemas).length > 0) {
            return;
        }

        setConsultando(true);
        try {
            const dados = await consultarManifestacaoPorProtocolo({
                protocolo: protocolo.trim(),
                cpf: cpf.replace(/\D/g, "")
            });

            setResultado(dados);
        } catch (e) {
            setErro(e.message || "Não foi possível consultar a manifestação.");
        } finally {
            setConsultando(false);
        }
    };

    return (
        <section className="site-section site-section-alt" id="acompanhar">
            <div className="site-container">
                <div className="site-section-head">
                    <span className="site-eyebrow">Já registrou?</span>
                    <h2>Acompanhe sua manifestação</h2>
                </div>

                <div className="site-card ua-card ua-ouvidoria__form-card">
                    <form className="ua-ouvidoria__form" onSubmit={consultar} noValidate>
                        <div className="ua-ouvidoria__campo">
                            <label htmlFor="acomp-protocolo">
                                Protocolo <span className="ua-obrigatorio" aria-hidden="true">*</span>
                            </label>
                            <InputText
                                id="acomp-protocolo"
                                className={erros.protocolo ? "p-invalid" : ""}
                                value={protocolo}
                                maxLength={30}
                                placeholder="OUV-..."
                                onChange={(e) => {
                                    setProtocolo(e.target.value);
                                    setErros({ ...erros, protocolo: "" });
                                }}
                            />
                            {erros.protocolo && <small className="ua-erro-campo">{erros.protocolo}</small>}
                        </div>

                        <div className="ua-ouvidoria__campo">
                            <label htmlFor="acomp-cpf">CPF de quem registrou <span className="ua-obrigatorio" aria-hidden="true">*</span></label>
                            <InputText
                                id="acomp-cpf"
                                className={erros.cpf ? "p-invalid" : ""}
                                value={cpf}
                                inputMode="numeric"
                                placeholder="000.000.000-00"
                                onChange={(e) => {
                                    setCpf(mascararCpf(e.target.value));
                                    setErros({ ...erros, cpf: "" });
                                }}
                            />
                            {erros.cpf && <small className="ua-erro-campo">{erros.cpf}</small>}
                        </div>

                        {erro && <Message severity="error" text={erro} className="ua-ouvidoria__campo--largo" />}

                        <div className="ua-ouvidoria__campo--largo">
                            <Button
                                type="submit"
                                label="Consultar"
                                icon="pi pi-search"
                                loading={consultando}
                            />
                        </div>
                    </form>

                    {resultado && (
                        <div className="ua-acompanhar__resultado" role="status">
                            <div className="ua-acompanhar__cabeca">
                                <strong>{resultado.protocolo}</strong>
                                <Tag
                                    value={STATUS[resultado.status]?.rotulo ?? resultado.status}
                                    severity={STATUS[resultado.status]?.severidade ?? "info"}
                                />
                            </div>

                            <dl className="ua-info__dados">
                                <div>
                                    <dt>Tipo</dt>
                                    <dd>{TIPOS[resultado.tipo] ?? resultado.tipo}</dd>
                                </div>
                                <div>
                                    <dt>Registrada em</dt>
                                    <dd>{formatarData(resultado.criadoEm)}</dd>
                                </div>
                                {resultado.prazoResposta && (
                                    <div>
                                        <dt>Prazo de resposta</dt>
                                        <dd>{formatarDia(resultado.prazoResposta)}</dd>
                                    </div>
                                )}
                            </dl>

                            <h3>Sua mensagem</h3>
                            <p className="muted ua-acompanhar__texto">{resultado.descricao}</p>

                            {resultado.respostas.length === 0 && !resultado.respostaFinal && (
                                <p className="muted">Ainda não há resposta da ouvidoria. Assim que houver, ela aparece aqui.</p>
                            )}

                            {resultado.respostas.length > 0 && (
                                <>
                                    <h3>Respostas da ouvidoria</h3>
                                    <ul className="ua-acompanhar__respostas">
                                        {resultado.respostas.map((resposta, indice) => (
                                            <li key={indice}>
                                                <small className="muted">{formatarData(resposta.criadoEm)}</small>
                                                <p className="ua-acompanhar__texto">{resposta.mensagem}</p>
                                            </li>
                                        ))}
                                    </ul>
                                </>
                            )}

                            {resultado.respostaFinal && (
                                <>
                                    <h3>Resposta final</h3>
                                    <p className="ua-acompanhar__texto">{resultado.respostaFinal}</p>
                                </>
                            )}
                        </div>
                    )}
                </div>
            </div>
        </section>
    );
}
