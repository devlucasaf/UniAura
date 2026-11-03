import { api } from "@/lib/api";

// --- CONSOME POST /marcarMensagemDeContatoComoRespondida.v1 ---
function marcarMensagemDeContatoComoRespondida(dados) {
    return api("/uniaura/marcarMensagemDeContatoComoRespondida.v1", { metodo: "POST", corpo: dados });
}

export { marcarMensagemDeContatoComoRespondida };
