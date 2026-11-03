import { api } from "@/lib/api";

// --- CONSOME GET /pesquisarMinhasTurmasDoSemestre.v1 ---
function pesquisarMinhasTurmasDoSemestre() {
    return api("/uniaura/pesquisarMinhasTurmasDoSemestre.v1");
}

export { pesquisarMinhasTurmasDoSemestre };
