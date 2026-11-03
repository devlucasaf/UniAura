"use client";

import MolduraAluno     from "@/screens/portal-do-aluno/MolduraAluno";
import CurriculoAluno   from "@/screens/portal-do-aluno/CurriculoAluno";

// --- PÁGINA "CURRÍCULO" DO ALUNO ---
export default function AlunoCurriculoPage() {
    return (
        <MolduraAluno titulo="Currículo">
            <CurriculoAluno />
        </MolduraAluno>
    );
}
