import { api } from "@/lib/api";

// --- CONSOME POST /consultarManifestacaoPorProtocolo.v1 ---
function consultarManifestacaoPorProtocolo(dados) {
    return api("/uniaura/consultarManifestacaoPorProtocolo.v1", { metodo: "POST", corpo: dados });
}

export { consultarManifestacaoPorProtocolo };
