import { api, query } from "@/lib/api";

// --- CONSOME GET /pesquisarMinhasNotificacoes.v1 ---
function pesquisarMinhasNotificacoes(parametros = {}) {
    return api(`/uniaura/pesquisarMinhasNotificacoes.v1${query(parametros)}`);
}

export { pesquisarMinhasNotificacoes };
