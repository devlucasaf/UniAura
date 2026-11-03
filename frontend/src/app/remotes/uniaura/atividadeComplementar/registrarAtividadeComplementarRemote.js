import { api } from "@/lib/api";

// --- CONSOME POST /registrarAtividadeComplementar.v1 ---
function registrarAtividadeComplementar(dados) {
    return api("/uniaura/registrarAtividadeComplementar.v1", { metodo: "POST", corpo: dados });
}

export { registrarAtividadeComplementar };
