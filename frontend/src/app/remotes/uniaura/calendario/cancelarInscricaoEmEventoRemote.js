import { api } from "@/lib/api";

// --- CONSOME POST /cancelarInscricaoEmEvento.v1 ---
function cancelarInscricaoEmEvento(dados) {
    return api("/uniaura/cancelarInscricaoEmEvento.v1", { metodo: "POST", corpo: dados });
}

export { cancelarInscricaoEmEvento };
