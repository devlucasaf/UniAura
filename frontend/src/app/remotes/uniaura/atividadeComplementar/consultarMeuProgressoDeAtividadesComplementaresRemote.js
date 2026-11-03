import { api } from "@/lib/api";

// --- CONSOME GET /consultarMeuProgressoDeAtividadesComplementares.v1 ---
function consultarMeuProgressoDeAtividadesComplementares() {
    return api("/uniaura/consultarMeuProgressoDeAtividadesComplementares.v1");
}

export { consultarMeuProgressoDeAtividadesComplementares };
