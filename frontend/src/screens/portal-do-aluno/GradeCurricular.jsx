"use client";

import Link             from "next/link";
import TabelaDeGrade    from "./TabelaDeGrade";
import useGradeDoAluno  from "./useGradeDoAluno";

// --- GRADE HORÁRIA SEMANAL DO ALUNO, COM AS AULAS DAS TURMAS EM QUE ELE ESTÁ MATRICULADO ---
export default function GradeCurricular() {
    const { carregando, erro, aulas } = useGradeDoAluno();

    return (
        <div className="ua-aluno-home">
            <div className="ua-aluno-saudacao">
                <h1>Grade horária curricular</h1>
                <nav className="ua-aluno-migalhas" aria-label="Você está aqui">
                    <Link href="/portal-do-aluno/home">Home</Link>
                    <span aria-hidden="true">/</span>
                    <span aria-current="page">Grade horária curricular</span>
                </nav>
            </div>

            {carregando && <p className="muted">Carregando a sua grade...</p>}

            {erro && (
                <div className="ua-card">
                    <p>{erro}</p>
                </div>
            )}

            {!carregando && !erro && aulas.length === 0 && (
                <div className="ua-card">
                    <p>Você ainda não está matriculado em nenhuma turma, então não há aulas na sua grade. A secretaria faz a matrícula na turma do semestre.</p>
                </div>
            )}

            {aulas.length > 0 && <TabelaDeGrade aulas={aulas} />}
        </div>
    );
}
