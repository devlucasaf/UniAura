import { cards, filtros }       from "./cursosCatalogo";
import { cursosPorSlug }        from "./cursos";
import { AREA_URL_POR_VALOR }   from "./areasCursos";

// --- CURSOS OFERECIDOS A DISTÂNCIA ---
export const SLUGS_EAD = [
    "analise-e-desenvolvimento-de-sistemas",
    "ciencia-da-computacao",
    "ciencia-de-dados",
    "engenharia-de-software",
    "administracao",
    "ciencias-contabeis",
    "ciencias-economicas",
    "marketing",
    "gestao-comercial",
    "design",
    "publicidade-propaganda",
    "fotografia",
    "moda"
];

// --- CURSOS QUE A REGULAMENTAÇÃO NÃO PERMITE OFERECER 100% A DISTÂNCIA ---
export const CURSOS_SO_PRESENCIAIS = [
    {
        nome: "Medicina, Odontologia, Enfermagem e Psicologia",
        motivo: "O decreto proíbe a oferta a distância. Esses cursos só podem ser presenciais."
    },
    {
        nome: "Direito",
        motivo: "O decreto proíbe a oferta a distância. O curso só pode ser presencial."
    },
    {
        nome: "Demais cursos da saúde e licenciaturas",
        motivo: "Só podem ser semipresenciais, com parte da carga horária em atividades presenciais."
    }
];

// --- CARTÕES DA LISTA ---
export const cardsEad = cards
    .filter((card) => SLUGS_EAD.includes(card.slug))
    .map((card) => ({ ...card, tag: `${card.tag} · EAD` }));

// --- FILTROS DA LISTA ---
const areasComCurso = new Set(cardsEad.map((card) => card.area));

export const filtrosEad = filtros.filter((filtro) => filtro.valor === "todos" || areasComCurso.has(filtro.valor));

// --- PALAVRA DA URL DE UM CURSO EAD ---
export function areaUrlDoCursoEad(slug) {
    const card = cardsEad.find((item) => item.slug === slug);

    return card ? (AREA_URL_POR_VALOR[card.area] || card.area) : undefined;
}

// --- DADOS DA PÁGINA DE UM CURSO EAD ---
export function cursoEad(slug) {
    const base = cursosPorSlug[slug];

    if (!base || !SLUGS_EAD.includes(slug)) {
        return undefined;
    }

    return {
        ...base,
        eyebrow: base.eyebrow.replace("Graduação", "Graduação EAD"),
        stats: base.stats.map((estatistica) => (
            estatistica.label === "modalidade" ? { ...estatistica, valor: "EAD" } : estatistica
        ))
    };
}

// --- ÁREAS E CURSOS EAD NO FORMATO DO PAINEL DO MENU "CURSOS" ---
const TITULO_DA_AREA = {
    tecnologia: "Tecnologia",
    engenharias: "Engenharias",
    saude: "Saúde",
    negocios: "Negócios",
    humanas: "Humanas",
    artes: "Artes"
};

export function areasEadParaMenu() {
    const grupos = new Map();

    cardsEad.forEach((card) => {
        const palavra = AREA_URL_POR_VALOR[card.area] || card.area;

        if (!grupos.has(palavra)) {
            grupos.set(palavra, { area: TITULO_DA_AREA[palavra] ?? palavra, cursos: [] });
        }

        grupos.get(palavra).cursos.push({
            nome: card.titulo,
            rota: `/web/cursos/graduacao-ead/${palavra}/${card.slug}`
        });
    });

    return [...grupos.values()];
}
