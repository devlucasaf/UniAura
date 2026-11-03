import { api } from "@/lib/api";

// --- CONSOME POST /registrarAvaliacaoDocente.v1 ---
function registrarAvaliacaoDocente(dados) {
    return api("/uniaura/registrarAvaliacaoDocente.v1", { metodo: "POST", corpo: dados });
}

export { registrarAvaliacaoDocente };
