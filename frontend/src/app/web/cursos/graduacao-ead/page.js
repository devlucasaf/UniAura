"use client";

import Link                                             from "next/link";
import ListaDeCursos                                    from "@/components/web/ListaDeCursos";
import { cardsEad, filtrosEad, CURSOS_SO_PRESENCIAIS }  from "@/data/cursosEad";

const COMO_FUNCIONA = [
    {
        titulo: "Aulas online",
        icone: "pi pi-desktop",
        texto: "Videoaulas, materiais e atividades no ambiente virtual, no horário que combinar com a sua rotina."
    },
    {
        titulo: "Tutoria e professores",
        icone: "pi pi-comments",
        texto: "Tutores e professores respondem dúvidas e acompanham o seu progresso ao longo do curso."
    },
    {
        titulo: "Provas e atividades presenciais",
        icone: "pi pi-map-marker",
        texto: "As avaliações e as atividades práticas previstas no projeto do curso acontecem em polo presencial."
    }
];

// --- GRADUAÇÃO EAD ---
export default function GraduacaoEadPage() {
    return (
        <ListaDeCursos titulo="Graduação EAD" subtitulo="Estude a distância, no seu ritmo, com o acompanhamento de professores e tutores. Estes são os cursos que a regulamentação do MEC permite oferecer nesse formato."
                filtros={filtrosEad} cards={cardsEad} rotaBase="/web/cursos/graduacao-ead">
            <section className="ua-ead__bloco" aria-labelledby="tituloComoFuncionaEad">
                <h2 id="tituloComoFuncionaEad">Como funciona a graduação EAD</h2>
                <div className="site-cards">
                    {COMO_FUNCIONA.map((item) => (
                        <article key={item.titulo} className="site-card ua-card">
                            <span className="site-card-icon" aria-hidden="true">
                                <i className={item.icone} />
                            </span>
                            <h3>{item.titulo}</h3>
                            <p className="muted">{item.texto}</p>
                        </article>
                    ))}
                </div>
            </section>

            <section className="ua-ead__bloco" aria-labelledby="tituloNaoEad">
                <h2 id="tituloNaoEad">Cursos que não podem ser 100% a distância</h2>
                <p className="muted">
                    O Decreto nº 12.456/2025 define quais cursos precisam ter aulas presenciais. Por isso eles estão
                    na <Link className="ua-link-destaque" href="/web/cursos/graduacao-presencial">graduação presencial</Link>.
                </p>

                <ul className="ua-ead__restricoes">
                    {CURSOS_SO_PRESENCIAIS.map((item) => (
                        <li key={item.nome} className="site-card ua-card">
                            <strong>{item.nome}</strong>
                            <span className="muted">{item.motivo}</span>
                        </li>
                    ))}
                </ul>

                <p className="muted ua-ead__aviso">
                    A regulamentação pode mudar, e o decreto é questionado no STF. Confira sempre as regras vigentes
                    com a secretaria antes de se matricular.
                </p>
            </section>
        </ListaDeCursos>
    );
}
