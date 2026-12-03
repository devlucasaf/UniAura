"use client";

import { useState }            from "react";
import Link                    from "next/link";
import { SelectButton }        from "primereact/selectbutton";
import { AREA_URL_POR_VALOR }  from "@/data/areasCursos";

// --- LISTA DE CURSOS COM FILTRO POR ÁREA, USADA PELA GRADUAÇÃO PRESENCIAL E PELA EAD ---
export default function ListaDeCursos({ titulo, subtitulo, filtros, cards, rotaBase, children }) {
    const [filtroAtivo, setFiltroAtivo] = useState("todos");

    const visiveis = cards.filter((card) => filtroAtivo === "todos" || card.area === filtroAtivo);

    return (
        <>
            <div className="cursos-page grad-page">
                <div className="grad-container">
                    <header className="cursos-header">
                        <h1>{titulo}</h1>
                        <p>{subtitulo}</p>
                    </header>

                    <div className="cursos-filtros" role="tablist" aria-label="Filtrar cursos por área de atuação">
                        <SelectButton
                            value={filtroAtivo}
                            onChange={(evento) => evento.value && setFiltroAtivo(evento.value)}
                            options={filtros.map((filtro) => ({ label: filtro.label, value: filtro.valor }))}
                        />
                    </div>

                    <p className="cursos-contador muted" aria-live="polite">
                        {visiveis.length === 1 ? "1 curso encontrado" : `${visiveis.length} cursos encontrados`}
                    </p>

                    <div className="cursos-grid" role="tabpanel">
                        {visiveis.map((card) => {
                            const conteudo = (
                                <>
                                    <div className="curso-card-icon" aria-hidden="true">
                                        <svg
                                            viewBox="0 0 24 24"
                                            width="24"
                                            height="24"
                                            fill="none"
                                            stroke="currentColor"
                                            strokeWidth="1.8"
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            // SVG ESTÁTICO DO REPOSITÓRIO (src/data/cursosCatalogo.js), NUNCA DA API NEM DO USUÁRIO
                                            // eslint-disable-next-line react/no-danger
                                            dangerouslySetInnerHTML={{ __html: card.iconeSvg }}
                                        />
                                    </div>
                                    <h2>{card.titulo}</h2>
                                    <p>{card.descricao}</p>
                                    <span className="curso-card-tag">{card.tag}</span>
                                </>
                            );

                            const estilo = { "--curso-cor": card.cor };

                            const areaUrl = AREA_URL_POR_VALOR[card.area] || card.area;

                            return card.slug ? (
                                <Link key={card.titulo} href={`${rotaBase}/${areaUrl}/${card.slug}`} className="curso-card" style={estilo}>
                                    {conteudo}
                                </Link>
                            ) : (
                                <span key={card.titulo} className="curso-card" style={estilo} aria-disabled="true">
                                    {conteudo}
                                </span>
                            );
                        })}
                    </div>

                    {visiveis.length === 0 && (
                        <p className="cursos-vazio">Nenhum curso encontrado nesta área.</p>
                    )}

                    {children}
                </div>
            </div>
        </>
    );
}
