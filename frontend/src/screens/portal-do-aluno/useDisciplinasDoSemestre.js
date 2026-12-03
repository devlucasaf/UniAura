"use client";

import { useEffect, useState }          from "react";
import { pesquisarDisciplinasDoAluno }  from "@/app/remotes/uniaura/academico/pesquisarDisciplinasDoAlunoRemote";
import { obterUsuario }                  from "@/lib/auth";
import { aoEncerrarSessao }              from "@/lib/sessao";

// --- UMA ÚNICA CONSULTA POR USUÁRIO LOGADO, COMPARTILHADA PELOS PAINÉIS DA HOME ---
// O cache fica em variável de módulo, que sobrevive à navegação: por isso ele é identificado pelo usuário a que pertence
// e é descartado quando a sessão termina. Sem isso, quem entrasse depois, sem recarregar a página, veria o curso do anterior.
let consultaEmAndamento = null;
let usuarioDaConsulta = null;

aoEncerrarSessao(() => {
    consultaEmAndamento = null;
    usuarioDaConsulta = null;
});

function consultarCursoDoAluno() {
    const usuarioAtual = obterUsuario()?.uid ?? null;

    if (consultaEmAndamento && usuarioDaConsulta !== usuarioAtual) {
        consultaEmAndamento = null;
    }

    if (!consultaEmAndamento) {
        usuarioDaConsulta = usuarioAtual;
        consultaEmAndamento = pesquisarDisciplinasDoAluno().catch((erro) => {
            consultaEmAndamento = null;
            throw erro;
        });
    }

    return consultaEmAndamento;
}

// --- CURSO E DISCIPLINAS DO SEMESTRE ATUAL DO ALUNO LOGADO, CONFORME O CURSO EM QUE ELE ESTÁ MATRICULADO ---
export default function useDisciplinasDoSemestre() {
    const [estado, setEstado] = useState({ carregando: true, curso: null, disciplinas: [] });

    useEffect(() => {
        consultarCursoDoAluno()
            .then((dados) => {
                const matriz = dados.matriz ?? [];
                const posicao = Math.min(dados.semestreAtual ?? 1, matriz.length) - 1;

                setEstado({
                    carregando: false,
                    curso: dados.titulo,
                    disciplinas: matriz[posicao]?.disciplinas ?? []
                });
            })
            .catch(() => setEstado({ carregando: false, curso: null, disciplinas: [] }));
    }, []);

    return estado;
}
