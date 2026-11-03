import { api } from "@/lib/api";

// --- CONSOME POST /registrarMensagemDeContato.v1 ---
function registrarMensagemDeContato(dados) {
    return api("/uniaura/registrarMensagemDeContato.v1", { metodo: "POST", corpo: dados });
}

export { registrarMensagemDeContato };
