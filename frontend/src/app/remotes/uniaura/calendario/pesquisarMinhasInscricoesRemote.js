import { api } from "@/lib/api";

// --- CONSOME GET /pesquisarMinhasInscricoes.v1 ---
function pesquisarMinhasInscricoes() {
    return api("/uniaura/pesquisarMinhasInscricoes.v1");
}

export { pesquisarMinhasInscricoes };
