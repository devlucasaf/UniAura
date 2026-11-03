import { api } from "@/lib/api";

// --- CONSOME POST /removerAtividadeComplementar.v1 ---
function removerAtividadeComplementar(dados) {
    return api("/uniaura/removerAtividadeComplementar.v1", { metodo: "POST", corpo: dados });
}

export { removerAtividadeComplementar };
