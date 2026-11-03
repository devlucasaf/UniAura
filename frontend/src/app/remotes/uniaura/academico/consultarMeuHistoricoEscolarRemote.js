import { api } from "@/lib/api";

// --- CONSOME GET /consultarMeuHistoricoEscolar.v1 ---
function consultarMeuHistoricoEscolar() {
    return api("/uniaura/consultarMeuHistoricoEscolar.v1");
}

export { consultarMeuHistoricoEscolar };
