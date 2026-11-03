"use client";

import MolduraAluno from "@/screens/portal-do-aluno/MolduraAluno";
import InformacoesAluno from "@/screens/portal-do-aluno/InformacoesAluno";

// --- PÁGINA "INFORMAÇÕES" DO ALUNO ---
export default function AlunoInformacoesPage() {
    return (
        <MolduraAluno titulo="Informações">
            <InformacoesAluno />
        </MolduraAluno>
    );
}
