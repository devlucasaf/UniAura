"use client";

import ListaDeCursos                                        from "@/components/web/ListaDeCursos";
import { tituloPagina, subtituloPagina, filtros, cards }    from "@/data/cursosCatalogo";

// --- PÁGINA DE LISTAGEM DOS CURSOS DE GRADUAÇÃO PRESENCIAL, COM FILTRO POR ÁREA ---
export default function CursosPage() {
    return (
        <ListaDeCursos
            titulo={tituloPagina}
            subtitulo={subtituloPagina}
            filtros={filtros}
            cards={cards}
            rotaBase="/web/cursos/graduacao-presencial"
        />
    );
}
