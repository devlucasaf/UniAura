"use client";

import MolduraAluno     from "@/screens/portal-do-aluno/MolduraAluno";
import GradeCurricular  from "@/screens/portal-do-aluno/GradeCurricular";

// --- PÁGINA "GRADE HORÁRIA CURRICULAR" DO ALUNO ---
export default function AlunoGradeCurricularPage() {
    return (
        <MolduraAluno titulo="Grade horária curricular">
            <GradeCurricular />
        </MolduraAluno>
    );
}
