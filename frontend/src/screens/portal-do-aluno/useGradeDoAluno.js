"use client";

import { useEffect, useState }          from "react";
import { consultarMinhaGradeHoraria }   from "@/app/remotes/uniaura/academico/consultarMinhaGradeHorariaRemote";

// --- AULAS REAIS DA SEMANA DO ALUNO LOGADO, CONFORME AS TURMAS EM QUE ELE ESTÁ MATRICULADO ---
export default function useGradeDoAluno() {
    const [estado, setEstado] = useState({ carregando: true, erro: "", aulas: [] });

    useEffect(() => {
        consultarMinhaGradeHoraria()
            .then((dados) => setEstado({ carregando: false, erro: "", aulas: dados.aulas }))
            .catch((erro) => setEstado({ carregando: false, erro: erro?.message ?? "Não foi possível carregar a grade.", aulas: [] }));
    }, []);

    return estado;
}
