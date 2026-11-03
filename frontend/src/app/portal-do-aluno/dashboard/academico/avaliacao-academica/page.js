"use client";

import MolduraAluno         from "@/screens/portal-do-aluno/MolduraAluno";
import AvaliacaoAcademica   from "@/screens/portal-do-aluno/AvaliacaoAcademica";

// --- PÁGINA "AVALIAÇÃO ACADÊMICA" DO ALUNO ---
export default function AlunoAvaliacaoAcademicaPage() {
    return (
        <MolduraAluno titulo="Avaliação acadêmica">
            <AvaliacaoAcademica />
        </MolduraAluno>
    );
}
