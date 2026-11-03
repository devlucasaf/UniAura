"use client";

import Link          from "next/link";
import { useRouter } from "next/navigation";
import { Button }    from "primereact/button";

const PRINCIPIOS = [
    {
        titulo: "Transparência",
        icone: "pi pi-eye",
        texto: "Publicamos de forma clara os números sobre salários e cargos, sem expor nenhuma pessoa."
    },
    {
        titulo: "Igualdade de remuneração",
        icone: "pi pi-percentage",
        texto: "Mulheres e homens que exercem a mesma função devem receber o mesmo salário."
    },
    {
        titulo: "Oportunidades iguais",
        icone: "pi pi-users",
        texto: "Contratação, promoção e acesso a cargos de direção com critérios objetivos e iguais para todos."
    },
    {
        titulo: "Combate à discriminação",
        icone: "pi pi-shield",
        texto: "Canais seguros para denunciar desigualdade, assédio e discriminação, com proteção a quem denuncia."
    }
];

// --- INDICADORES DO RELATÓRIO. OS VALORES SÓ ENTRAM QUANDO O RELATÓRIO REAL FOR PUBLICADO ---
const INDICADORES = [
    {
        nome: "Proporção de mulheres e homens no quadro",
        descricao: "Percentual de cada gênero entre todos os docentes e funcionários."
    },
    {
        nome: "Proporção de mulheres em cargos de direção e gerência",
        descricao: "Participação feminina na reitoria, nas pró-reitorias, nas coordenações e nas chefias."
    },
    {
        nome: "Razão entre o salário médio de mulheres e de homens",
        descricao: "Salário médio das mulheres dividido pelo dos homens. Igualdade total é 100%."
    },
    {
        nome: "Razão entre o salário médio, por cargo e função",
        descricao: "A mesma comparação, feita separadamente para quem exerce a mesma função."
    },
    {
        nome: "Diferença por raça e etnia, em cada cargo",
        descricao: "Cruzamento dos dados de gênero com raça e etnia, para enxergar desigualdades somadas."
    },
    {
        nome: "Políticas de contratação, promoção e permanência",
        descricao: "Medidas adotadas para igualdade de oportunidades e apoio à maternidade e à paternidade."
    }
];

const CICLOS = [
    {
        titulo: "Março",
        texto: "Publicação do relatório do segundo semestre do ano anterior."
    },
    {
        titulo: "Setembro",
        texto: "Publicação do relatório do primeiro semestre do ano em curso."
    }
];

const MEDIDAS = [
    "Revisão periódica de salários e de enquadramentos por função.",
    "Critérios públicos e objetivos para promoção e progressão na carreira.",
    "Processos seletivos com avaliação padronizada, sem exigir informações pessoais desnecessárias.",
    "Programas de apoio à maternidade, à paternidade e à conciliação entre trabalho e vida pessoal.",
    "Capacitação de gestores sobre vieses e igualdade de gênero.",
    "Canal de denúncia sigiloso, com apuração e resposta."
];

const PERGUNTAS = [
    {
        pergunta: "Por que a universidade publica esse relatório?",
        resposta: "A Lei nº 14.611/2023 exige que empresas e instituições com 100 ou mais empregados divulguem, duas vezes por ano, dados sobre remuneração e cargos de mulheres e homens."
    },
    {
        pergunta: "O relatório mostra o salário de cada pessoa?",
        resposta: "Não. Os dados são agregados, como médias e proporções, para proteger a privacidade de quem trabalha na universidade."
    },
    {
        pergunta: "Onde encontro os relatórios anteriores?",
        resposta: "Cada relatório publicado fica disponível nesta página, no mesmo local, para consulta e comparação ao longo do tempo."
    },
    {
        pergunta: "Como denuncio uma situação de desigualdade ou discriminação?",
        resposta: "Pelo canal de contato do site ou pela ouvidoria. O relato é tratado com sigilo, e a proteção contra retaliação é garantida por lei."
    },
    {
        pergunta: "O que acontece se o relatório mostrar uma diferença?",
        resposta: "A universidade apresenta um plano de ação com metas e prazos para reduzir a desigualdade, com acompanhamento no ciclo seguinte."
    }
];

// --- PÁGINA INSTITUCIONAL "RELATÓRIO DE TRANSPARÊNCIA E IGUALDADE SALARIAL": PRINCÍPIOS, INDICADORES, CICLOS E PERGUNTAS ---
export default function RelatorioDeTransparenciaPage() {
    const router = useRouter();

    return (
        <>
            <nav className="site-breadcrumb" aria-label="Você está aqui">
                <div className="site-container">
                    <Link href="/web/home">Início</Link>
                    <span aria-hidden="true">›</span>
                    <span>Institucional</span>
                    <span aria-hidden="true">›</span>
                    <span className="site-breadcrumb-atual">Relatório de Transparência e Igualdade Salarial</span>
                </div>
            </nav>

            <section className="site-pagina-hero">
                <div className="site-container">
                    <span className="site-eyebrow">Institucional</span>
                    <h1>Relatório de Transparência e Igualdade Salarial de Mulheres e Homens</h1>
                    <p className="site-pagina-hero-lead">
                        Mulheres e homens que fazem o mesmo trabalho devem ganhar o mesmo. Por isso a UniAura divulga,
                        duas vezes por ano, os números de salários e cargos da universidade.
                    </p>
                </div>
            </section>

            {/* --- NÚMEROS PRINCIPAIS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="ua-atividades__numeros">
                        <div className="site-card ua-card">
                            <strong>2 por ano</strong>
                            <span>relatórios, em março e em setembro</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Lei 14.611</strong>
                            <span>de 2023, sobre igualdade salarial</span>
                        </div>
                        <div className="site-card ua-card">
                            <strong>Dados agregados</strong>
                            <span>ninguém é identificado</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* --- PRINCÍPIOS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Nosso compromisso</span>
                        <h2>O que defendemos</h2>
                    </div>

                    <div className="site-cards ua-relatorio__quatro">
                        {PRINCIPIOS.map((principio) => (
                            <article key={principio.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={principio.icone} />
                                </span>
                                <h3>{principio.titulo}</h3>
                                <p className="muted">{principio.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            {/* --- INDICADORES --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">O que o relatório mostra</span>
                        <h2>Indicadores acompanhados</h2>
                        <p className="muted">Os valores serão publicados aqui assim que o primeiro relatório for concluído.</p>
                    </div>

                    <div className="site-card ua-card ua-relatorio__tabela">
                        <table>
                            <thead>
                                <tr>
                                    <th scope="col">Indicador</th>
                                    <th scope="col">Situação</th>
                                </tr>
                            </thead>
                            <tbody>
                                {INDICADORES.map((indicador) => (
                                    <tr key={indicador.nome}>
                                        <td>
                                            <strong>{indicador.nome}</strong>
                                            <small className="muted">{indicador.descricao}</small>
                                        </td>
                                        <td><span className="ua-relatorio__selo">A divulgar</span></td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </div>
            </section>

            {/* --- CICLOS E MEDIDAS --- */}
            <section className="site-section site-section-alt">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Calendário e ações</span>
                        <h2>Quando publicamos e o que fazemos</h2>
                    </div>

                    <div className="site-cards ua-marca__duas-colunas">
                        <article className="site-card ua-card">
                            <h3><i className="pi pi-calendar" aria-hidden="true" /> Datas de publicação</h3>
                            <ul className="ua-relatorio__ciclos">
                                {CICLOS.map((ciclo) => (
                                    <li key={ciclo.titulo}>
                                        <strong>{ciclo.titulo}</strong>
                                        <span className="muted">{ciclo.texto}</span>
                                    </li>
                                ))}
                            </ul>
                        </article>

                        <article className="site-card ua-card ua-marca__pratica ua-marca__pratica--certo">
                            <h3><i className="pi pi-check-circle" aria-hidden="true" /> Medidas de igualdade</h3>
                            <ul>
                                {MEDIDAS.map((medida) => <li key={medida}>{medida}</li>)}
                            </ul>
                        </article>
                    </div>
                </div>
            </section>

            {/* --- RELATÓRIOS PUBLICADOS --- */}
            <section className="site-section">
                <div className="site-container">
                    <div className="site-section-head">
                        <span className="site-eyebrow">Arquivo</span>
                        <h2>Relatórios publicados</h2>
                    </div>

                    <div className="site-card ua-card ua-relatorio__vazio">
                        <i className="pi pi-file" aria-hidden="true" />
                        <p><strong>Nenhum relatório publicado ainda.</strong></p>
                        <p className="muted">Quando o primeiro relatório for divulgado, ele ficará disponível para consulta e download nesta página.</p>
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
                    <h2>Viu algo que precisa mudar?</h2>
                    <p className="muted">Envie uma sugestão ou denúncia. O contato é tratado com sigilo.</p>
                    <Button label="Entrar em contato" size="large" onClick={() => router.push("/web/contato")} />
                </div>
            </section>
        </>
    );
}
