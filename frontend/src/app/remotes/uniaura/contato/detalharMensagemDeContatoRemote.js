import { api, query } from "@/lib/api";

// --- CONSOME GET /detalharMensagemDeContato.v1 ---
function detalharMensagemDeContato(uid) {
    return api(`/uniaura/detalharMensagemDeContato.v1${query({ uid })}`);
}

export { detalharMensagemDeContato };
