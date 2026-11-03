import { notFound }                                 from "next/navigation";
import CursoTemplate                                from "@/components/web/CursoTemplate";
import InformacoesEad                               from "@/components/web/InformacoesEad";
import { SLUGS_EAD, cursoEad, areaUrlDoCursoEad }   from "@/data/cursosEad";

// --- GERA OS PARÂMETROS ESTÁTICOS DE ÁREA E CURSO DOS CURSOS EAD ---
export function generateStaticParams() {
    return SLUGS_EAD
        .map((curso) => ({ "tema-curso": areaUrlDoCursoEad(curso), curso }))
        .filter((parametros) => parametros["tema-curso"]);
}

// --- GERA OS METADADOS DA PÁGINA DE ACORDO COM O CURSO ---
export async function generateMetadata({ params: parametros }) {
    const { "tema-curso": area, curso: slug } = await parametros;
    const curso = cursoEad(slug);

    if (!curso || areaUrlDoCursoEad(slug) !== area) {
        return {};
    }

    return { title: `${curso.subnavLabel} (EAD) — Universidade Aura` };
}

// --- PÁGINA DE UM CURSO DE GRADUAÇÃO EAD ---
export default async function CursoEadPage({ params: parametros }) {
    const { "tema-curso": area, curso: slug } = await parametros;
    const curso = cursoEad(slug);

    if (!curso || areaUrlDoCursoEad(slug) !== area) {
        notFound();
    }

    return <CursoTemplate curso={curso} extra={<InformacoesEad />} />;
}
