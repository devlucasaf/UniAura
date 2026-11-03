"use client";

import { useCallback, useEffect, useState }         from "react";
import { Button }                                   from "primereact/button";
import { DataTable }                                from "primereact/datatable";
import { Column }                                   from "primereact/column";
import { Dialog }                                   from "primereact/dialog";
import { Dropdown }                                 from "primereact/dropdown";
import { Tag }                                      from "primereact/tag";
import AppShell                                     from "@/components/interno/AppShell";
import { notificar }                                from "@/lib/notificar";
import { pesquisarMensagensDeContato }              from "@/app/remotes/uniaura/contato/pesquisarMensagensDeContatoRemote";
import { detalharMensagemDeContato }                from "@/app/remotes/uniaura/contato/detalharMensagemDeContatoRemote";
import { marcarMensagemDeContatoComoRespondida }    from "@/app/remotes/uniaura/contato/marcarMensagemDeContatoComoRespondidaRemote";

const POR_PAGINA = 20;

const SITUACOES = [
    { 
        label: "Todas",       
        value: null 
    },
    { 
        label: "Pendentes",   
        value: false 
    },
    { 
        label: "Respondidas", 
        value: true 
    }
];

const ASSUNTOS = [
    { 
        label: "Todos os assuntos",     
        value: null 
    },
    { 
        label: "Matrícula e ingresso",  
        value: "MATRICULA" 
    },
    { 
        label: "Secretaria acadêmica",  
        value: "SECRETARIA" 
    },
    { 
        label: "Financeiro",            
        value: "FINANCEIRO" 
    },
    { 
        label: "Coordenação de curso",  
        value: "COORDENACAO" 
    },
    { 
        label: "Biblioteca",            
        value: "BIBLIOTECA" 
    },
    { 
        label: "Ouvidoria",             
        value: "OUVIDORIA" 
    },
    { 
        label: "Outros",                
        value: "OUTROS" 
    }
];

const rotuloDoAssunto = (valor) => ASSUNTOS.find((assunto) => assunto.value === valor)?.label ?? valor;

const formatarDataHora = (texto) => new Date(texto).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });

// --- CAIXA DE ENTRADA DO FALE CONOSCO PARA A SECRETARIA ---
export default function SecretariaMensagensDeContatoPage() {
    const [lista,       setLista]       = useState([]);
    const [total,       setTotal]       = useState(0);
    const [primeiro,    setPrimeiro]    = useState(0);
    const [situacao,    setSituacao]    = useState(false);
    const [assunto,     setAssunto]     = useState(null);
    const [carregando,  setCarregando]  = useState(true);
    const [detalhe,     setDetalhe]     = useState(null);
    const [marcando,    setMarcando]    = useState(false);

    const carregar = useCallback(async () => {
        setCarregando(true);
        try {
            const parametros = { 
                de: primeiro, 
                qtd: POR_PAGINA, 
                ordem: "-criadoEm" 
            };

            if (situacao !== null) {
                parametros.respondida = situacao;
            }

            if (assunto !== null) {
                parametros.assunto = assunto;
            }

            const dados = await pesquisarMensagensDeContato(parametros);

            setLista(dados.lista);
            setTotal(dados.total);
        } catch (erro) {
            notificar(erro.message, "error");
        } finally {
            setCarregando(false);
        }
    }, [primeiro, situacao, assunto]);

    useEffect(() => {
        carregar();
    }, [carregar]);

    const abrir = async (linha) => {
        try {
            setDetalhe(await detalharMensagemDeContato(linha.uid));
        } catch (erro) {
            notificar(erro.message, "error");
        }
    };

    const marcar = async () => {
        setMarcando(true);
        try {
            await marcarMensagemDeContatoComoRespondida({ uid: detalhe.uid });
            notificar("Mensagem marcada como respondida.", "success");
            setDetalhe(null);
            await carregar();
        } catch (erro) {
            notificar(erro.message, "error");
        } finally {
            setMarcando(false);
        }
    };

    return (
        <AppShell titulo="Mensagens de contato" perfis={["SECRETARIA", "ADMIN"]}>
            <div className="ua-mensagens__filtros">
                <Dropdown 
                    value={situacao} 
                    options={SITUACOES} 
                    onChange={(e) => { 
                        setPrimeiro(0); 
                        setSituacao(e.value); 
                    }} 
                />
                <Dropdown 
                    value={assunto} 
                    options={ASSUNTOS} 
                    onChange={(e) => { 
                        setPrimeiro(0); 
                        setAssunto(e.value); 
                    }} 
                />
            </div>

            <DataTable value={lista} loading={carregando} lazy paginator rows={POR_PAGINA} first={primeiro} totalRecords={total}
                        onPage={(e) => setPrimeiro(e.first)} emptyMessage="Nenhuma mensagem encontrada." dataKey="uid">
                <Column header="Recebida em" body={(linha) => formatarDataHora(linha.criadoEm)} />
                <Column field="nome" header="Nome" />
                <Column header="Assunto" body={(linha) => rotuloDoAssunto(linha.assunto)} />
                <Column field="resumo" header="Mensagem" />
                <Column header="Situação" body={(linha) => (
                    linha.respondidaEm
                        ? <Tag value="Respondida" severity="success" />
                        : <Tag value="Pendente" severity="warning" />
                )} />
                <Column header="" body={(linha) => (
                    <Button 
                        type="button" 
                        icon="pi pi-eye" 
                        rounded 
                        text 
                        aria-label={`Abrir mensagem de ${linha.nome}`} 
                        onClick={() => abrir(linha)} 
                    />
                )} />
            </DataTable>

            <Dialog header={detalhe ? `Mensagem de ${detalhe.nome}` : ""} visible={Boolean(detalhe)} onHide={() => setDetalhe(null)}
                    style={{ width: "min(36rem, 94vw)" }} draggable={false} dismissableMask>
                {detalhe && (
                    <div className="ua-mensagens__detalhe">
                        <ul className="ua-disc__detalhe">
                            <li>
                                <span>Assunto</span>
                                <strong>{rotuloDoAssunto(detalhe.assunto)}</strong>
                            </li>
                            <li>
                                <span>E-mail</span>
                                <strong>
                                    <a href={`mailto:${detalhe.email}`}>{detalhe.email}</a>
                                </strong>
                            </li>
                            {detalhe.telefone && <li><span>Telefone</span><strong>{detalhe.telefone}</strong></li>}
                            <li>
                                <span>Recebida em</span>
                                <strong>{formatarDataHora(detalhe.criadoEm)}</strong>
                            </li>
                            {detalhe.respondidaEm && (
                                <li>
                                    <span>Respondida</span>
                                    <strong>{formatarDataHora(detalhe.respondidaEm)}{detalhe.respondidaPorNome ? ` por ${detalhe.respondidaPorNome}` : ""}</strong>
                                </li>
                            )}
                        </ul>

                        <p className="ua-mensagens__texto">{detalhe.mensagem}</p>

                        <div className="ua-avaliacao__acoes">
                            <Button 
                                type="button" 
                                label="Fechar" 
                                text 
                                onClick={() => setDetalhe(null)} 
                            />
                            {!detalhe.respondidaEm && (
                                <Button 
                                    type="button" 
                                    label="Marcar como respondida" 
                                    icon="pi pi-check" 
                                    loading={marcando} 
                                    onClick={marcar} 
                                />
                            )}
                        </div>
                    </div>
                )}
            </Dialog>
        </AppShell>
    );
}
