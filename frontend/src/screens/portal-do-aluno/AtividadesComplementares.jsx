"use client";

import { useCallback, useEffect, useState }                 from "react";
import Link                                                 from "next/link";
import { Button }                                           from "primereact/button";
import { Dialog }                                           from "primereact/dialog";
import { Dropdown }                                         from "primereact/dropdown";
import { InputNumber }                                      from "primereact/inputnumber";
import { InputText }                                        from "primereact/inputtext";
import { Tag }                                              from "primereact/tag";
import { notificar }                                        from "@/lib/notificar";
import { registrarAtividadeComplementar }                   from "@/app/remotes/uniaura/atividadeComplementar/registrarAtividadeComplementarRemote";
import { removerAtividadeComplementar }                     from "@/app/remotes/uniaura/atividadeComplementar/removerAtividadeComplementarRemote";
import { pesquisarMinhasAtividadesComplementares }          from "@/app/remotes/uniaura/atividadeComplementar/pesquisarMinhasAtividadesComplementaresRemote";
import { consultarMeuProgressoDeAtividadesComplementares }  from "@/app/remotes/uniaura/atividadeComplementar/consultarMeuProgressoDeAtividadesComplementaresRemote";

// --- CATEGORIAS DE ATIVIDADE COMPLEMENTAR, COM O MESMO VALOR GRAVADO NO BACKEND ---
const CATEGORIAS = [
    {
        value: "ENSINO",
        nome: "Ensino",
        label: "Ensino (monitoria, cursos)"
    },
    {
        value: "PESQUISA",
        nome: "Pesquisa",
        label: "Pesquisa (iniciação científica)"
    },
    {
        value: "EXTENSAO",
        nome: "Extensão",
        label: "Extensão (projetos e ações)"
    },
    {
        value: "EVENTOS",
        nome: "Eventos",
        label: "Eventos (palestras, congressos)"
    },
    {
        value: "CULTURA",
        nome: "Cultura",
        label: "Cultura e arte"
    },
    {
        value: "VOLUNTARIADO",
        nome: "Voluntariado",
        label: "Voluntariado"
    }
];

const STATUS = {
    PENDENTE: {
        rotulo: "Em análise",
        severidade: "warning"
    },
    APROVADA: {
        rotulo: "Aprovada",
        severidade: "success"
    },
    RECUSADA: {
        rotulo: "Recusada",
        severidade: "danger"
    }
};

const RAIO = 78;
const CIRCUNFERENCIA = 2 * Math.PI * RAIO;

const FORMULARIO_VAZIO = { descricao: "", categoria: "ENSINO", horas: 10 };

const nomeDaCategoria = (valor) => CATEGORIAS.find((categoria) => categoria.value === valor)?.nome ?? valor;

// --- ATIVIDADES COMPLEMENTARES ---
export default function AtividadesComplementares() {
    const [progresso,  setProgresso]  = useState(null);
    const [atividades, setAtividades] = useState([]);
    const [estado,     setEstado]     = useState("carregando");
    const [mensagem,   setMensagem]   = useState("");
    const [aberto,     setAberto]     = useState(false);
    const [salvando,   setSalvando]   = useState(false);
    const [formulario, setFormulario] = useState(FORMULARIO_VAZIO);

    // --- BUSCA NO BACKEND O PROGRESSO E A LISTA DE ATIVIDADES DO ALUNO LOGADO ---
    const carregar = useCallback(async () => {
        try {
            const [dadosProgresso, dadosLista] = await Promise.all([
                consultarMeuProgressoDeAtividadesComplementares(),
                pesquisarMinhasAtividadesComplementares({ de: 0, qtd: 100, ordem: "-criadoEm" })
            ]);

            setProgresso(dadosProgresso);
            setAtividades(dadosLista.lista);
            setEstado("pronto");
        } catch (erro) {
            setMensagem(erro?.message ?? "");
            setEstado("erro");
        }
    }, []);

    useEffect(() => {
        carregar();
    }, [carregar]);

    const registrar = async (evento) => {
        evento.preventDefault();

        if (!formulario.descricao.trim()) {
            notificar("Descreva a atividade realizada.", "warning");
            return;
        }

        if (!formulario.horas || formulario.horas < 1) {
            notificar("Informe a quantidade de horas.", "warning");
            return;
        }

        setSalvando(true);
        try {
            await registrarAtividadeComplementar({
                descricao: formulario.descricao.trim(),
                categoria: formulario.categoria,
                horas: formulario.horas
            });
            setFormulario(FORMULARIO_VAZIO);
            setAberto(false);
            notificar("Atividade registrada. Ela será analisada pela coordenação.", "success");
            await carregar();
        } catch (erro) {
            notificar(erro.message, "error");
        } finally {
            setSalvando(false);
        }
    };

    const remover = async (atividade) => {
        try {
            await removerAtividadeComplementar({ uid: atividade.uid });
            notificar("Atividade removida.", "info");
            await carregar();
        } catch (erro) {
            notificar(erro.message, "error");
        }
    };

    const horasTotais = progresso?.horasExigidas ?? 140;
    const validas = progresso?.horasConsideradas ?? 0;
    const faltam = progresso?.horasFaltantes ?? horasTotais;
    const pendentes = progresso?.horasPendentes ?? 0;
    const percentual = progresso?.percentual ?? 0;

    const porCategoria = CATEGORIAS.map((categoria) => {
        const dadosDaCategoria = progresso?.porCategoria.find((item) => item.categoria === categoria.value);

        return { ...categoria, horas: dadosDaCategoria?.horasAprovadas ?? 0 };
    });
    const maiorCategoria = Math.max(1, ...porCategoria.map((categoria) => categoria.horas));

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Atividades complementares</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Atividades complementares</span>
                </nav>
            </div>

            {estado === "carregando" && <p className="muted">Carregando as suas atividades...</p>}

            {estado === "erro" && (
                <div className="ua-card">
                    <p>{mensagem || "Não foi possível carregar as suas atividades. Tente novamente."}</p>
                </div>
            )}

            {estado === "pronto" && (
                <>
                    {/* --- GRÁFICO DE PROGRESSO --- */}
                    <section className="ua-card ua-complementares__resumo" aria-labelledby="tituloProgresso">
                        <div className="ua-complementares__grafico">
                            <svg viewBox="0 0 200 200" role="img"
                                    aria-label={`${validas} de ${horasTotais} horas concluídas, faltam ${faltam} horas`}>
                                <circle className="ua-complementares__trilho" cx="100" cy="100" r={RAIO} />
                                <circle
                                    className="ua-complementares__barra"
                                    cx="100"
                                    cy="100"
                                    r={RAIO}
                                    strokeDasharray={CIRCUNFERENCIA}
                                    strokeDashoffset={CIRCUNFERENCIA * (1 - validas / horasTotais)}
                                />
                            </svg>
                            <div className="ua-complementares__centro">
                                <strong>{percentual}%</strong>
                                <span>concluído</span>
                            </div>
                        </div>

                        <div className="ua-complementares__numeros">
                            <h2 id="tituloProgresso">Seu progresso</h2>
                            <p className="muted">O seu curso exige {horasTotais} horas de atividades complementares. Só contam as horas aprovadas pela coordenação.</p>

                            <dl>
                                <div>
                                    <dt>Aprovadas</dt>
                                    <dd>{validas} h</dd>
                                </div>
                                <div className="falta">
                                    <dt>Faltam</dt>
                                    <dd>{faltam} h</dd>
                                </div>
                                <div>
                                    <dt>Em análise</dt>
                                    <dd>{pendentes} h</dd>
                                </div>
                            </dl>

                            {faltam === 0 && <p className="ua-complementares__parabens">Você completou todas as horas exigidas.</p>}

                            <Button
                                type="button"
                                label="Registrar atividade"
                                icon="pi pi-plus"
                                onClick={() => setAberto(true)}
                            />
                        </div>
                    </section>

                    <div className="ua-aluno-colunas">
                        {/* --- HORAS APROVADAS POR CATEGORIA --- */}
                        <section className="ua-card" aria-labelledby="tituloCategorias">
                            <h2 id="tituloCategorias" className="ua-complementares__titulo">Horas aprovadas por categoria</h2>
                            <ul className="ua-complementares__categorias">
                                {porCategoria.map((categoria) => (
                                    <li key={categoria.value}>
                                        <span className="rotulo">{categoria.nome}</span>
                                        <div className="trilho" aria-hidden="true">
                                            <div className="preenchimento" style={{ width: `${(categoria.horas / maiorCategoria) * 100}%` }} />
                                        </div>
                                        <span className="valor">{categoria.horas} h</span>
                                    </li>
                                ))}
                            </ul>
                        </section>

                        {/* --- ATIVIDADES REGISTRADAS --- */}
                        <section className="ua-card" aria-labelledby="tituloRegistradas">
                            <h2 id="tituloRegistradas" className="ua-complementares__titulo">Atividades registradas</h2>

                            {atividades.length === 0 && (
                                <p className="muted">Nenhuma atividade registrada ainda. Use o botão &quot;Registrar atividade&quot; para começar.</p>
                            )}

                            <ul className="ua-complementares__lista">
                                {atividades.map((atividade) => (
                                    <li key={atividade.uid}>
                                        <div>
                                            <strong>{atividade.descricao}</strong>
                                            <small>
                                                {nomeDaCategoria(atividade.categoria)} · {new Date(atividade.criadoEm).toLocaleDateString("pt-BR")}{" "}
                                                <Tag value={STATUS[atividade.status].rotulo} severity={STATUS[atividade.status].severidade} />
                                            </small>
                                            {atividade.status === "RECUSADA" && atividade.motivoRecusa && (
                                                <small>Motivo: {atividade.motivoRecusa}</small>
                                            )}
                                        </div>
                                        <span className="horas">{atividade.horas} h</span>
                                        {atividade.status === "PENDENTE" ? (
                                            <Button
                                                type="button"
                                                icon="pi pi-trash"
                                                rounded
                                                text
                                                severity="danger"
                                                aria-label={`Remover ${atividade.descricao}`}
                                                onClick={() => remover(atividade)}
                                            />
                                        ) : (
                                            <span aria-hidden="true" />
                                        )}
                                    </li>
                                ))}
                            </ul>

                            <p className="muted ua-complementares__nota">
                                Cada atividade fica em análise até a coordenação aprovar ou recusar. Só atividades em análise podem ser removidas.
                            </p>
                        </section>
                    </div>
                </>
            )}

            <Dialog header="Registrar atividade" visible={aberto} onHide={() => setAberto(false)}
                    style={{ width: "min(28rem, 92vw)" }} draggable={false} dismissableMask>
                <form className="ua-form-login" noValidate onSubmit={registrar}>
                    <div className="field">
                        <label htmlFor="atividadeDescricao">Descrição</label>
                        <InputText
                            id="atividadeDescricao"
                            maxLength={300}
                            value={formulario.descricao}
                            onChange={(evento) => setFormulario({ ...formulario, descricao: evento.target.value })}
                        />
                    </div>

                    <div className="field">
                        <label htmlFor="atividadeCategoria">Categoria</label>
                        <Dropdown
                            inputId="atividadeCategoria"
                            options={CATEGORIAS}
                            value={formulario.categoria}
                            onChange={(evento) => setFormulario({ ...formulario, categoria: evento.value })}
                        />
                    </div>

                    <div className="field">
                        <label htmlFor="atividadeHoras">Horas</label>
                        <InputNumber
                            inputId="atividadeHoras"
                            min={1}
                            max={140}
                            suffix=" h"
                            value={formulario.horas}
                            onValueChange={(evento) => setFormulario({ ...formulario, horas: evento.value })}
                        />
                    </div>

                    <Button type="submit" label="Salvar" icon="pi pi-check" loading={salvando} />
                </form>
            </Dialog>
        </div>
    );
}
