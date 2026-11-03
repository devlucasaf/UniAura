import { api, query } from "@/lib/api";

// --- CONSOME GET /pesquisarMensagensDeContato.v1 ---
function pesquisarMensagensDeContato(parametros = {}) {
    return api(`/uniaura/pesquisarMensagensDeContato.v1${query(parametros)}`);
}

export { pesquisarMensagensDeContato };
