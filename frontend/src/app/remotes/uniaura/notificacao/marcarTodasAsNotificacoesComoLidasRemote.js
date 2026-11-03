import { api } from "@/lib/api";

// --- CONSOME POST /marcarTodasAsNotificacoesComoLidas.v1 ---
function marcarTodasAsNotificacoesComoLidas() {
    return api("/uniaura/marcarTodasAsNotificacoesComoLidas.v1", { metodo: "POST" });
}

export { marcarTodasAsNotificacoesComoLidas };
