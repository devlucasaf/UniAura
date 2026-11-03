import { api } from "@/lib/api";

// --- CONSOME POST /marcarNotificacaoComoLida.v1 ---
function marcarNotificacaoComoLida(dados) {
    return api("/uniaura/marcarNotificacaoComoLida.v1", { metodo: "POST", corpo: dados });
}

export { marcarNotificacaoComoLida };
