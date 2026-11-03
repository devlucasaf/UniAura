import { api, query } from "@/lib/api";

// --- CONSOME GET /pesquisarMinhasAtividadesComplementares.v1 ---
function pesquisarMinhasAtividadesComplementares(parametros = {}) {
    return api(`/uniaura/pesquisarMinhasAtividadesComplementares.v1${query(parametros)}`);
}

export { pesquisarMinhasAtividadesComplementares };
