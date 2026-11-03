import { api } from "@/lib/api";

// --- CONSOME POST /inscreverEmEvento.v1 ---
function inscreverEmEvento(dados) {
    return api("/uniaura/inscreverEmEvento.v1", { metodo: "POST", corpo: dados });
}

export { inscreverEmEvento };
