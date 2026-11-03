"use client";

import MolduraAluno     from "@/screens/portal-do-aluno/MolduraAluno";
import HistoricoEscolar from "@/screens/portal-do-aluno/HistoricoEscolar";

// --- PÁGINA "ACADÊMICO > HISTÓRICO ESCOLAR" DO ALUNO ---
export default function AlunoHistoricoEscolarPage() {
    return (
        <MolduraAluno titulo="Histórico escolar">
            <HistoricoEscolar />
        </MolduraAluno>
    );
}
