"use client";

import TabelaDeGrade    from "./TabelaDeGrade";
import useGradeDoAluno  from "./useGradeDoAluno";

// --- TABELA DE AULAS DA SEMANA NA HOME, COM AS TURMAS REAIS DO ALUNO ---
export default function GradeHoraria() {
    const { carregando, erro, aulas } = useGradeDoAluno();

    return (
        <section aria-labelledby="tituloGrade">
            <div className="ua-aluno-secao-cabecalho">
                <h2 id="tituloGrade">Meus cursos e horários</h2>
                <span className="muted">Grade da semana</span>
            </div>

            {carregando && <p className="muted">Carregando a sua grade...</p>}

            {erro && (
                <div className="ua-card">
                    <p>{erro}</p>
                </div>
            )}

            {!carregando && !erro && aulas.length === 0 && (
                <div className="ua-card">
                    <p className="muted">Você ainda não está matriculado em nenhuma turma. Assim que a secretaria fizer a matrícula, as aulas aparecem aqui.</p>
                </div>
            )}

            {aulas.length > 0 && <TabelaDeGrade aulas={aulas} />}
        </section>
    );
}
