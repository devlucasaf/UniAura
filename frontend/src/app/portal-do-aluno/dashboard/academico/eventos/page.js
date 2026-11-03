"use client";

import MolduraAluno from "@/screens/portal-do-aluno/MolduraAluno";
import EventosAluno from "@/screens/portal-do-aluno/EventosAluno";

// --- PÁGINA "EVENTOS" DO ALUNO ---
export default function AlunoEventosPage() {
    return (
        <MolduraAluno titulo="Eventos">
            <EventosAluno />
        </MolduraAluno>
    );
}
