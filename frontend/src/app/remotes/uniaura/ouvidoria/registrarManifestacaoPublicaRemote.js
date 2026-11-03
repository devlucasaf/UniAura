import { api } from "@/lib/api";

// --- CONSOME POST /registrarManifestacaoPublica.v1 ---
function registrarManifestacaoPublica(dados) {
    return api("/uniaura/registrarManifestacaoPublica.v1", { metodo: "POST", corpo: dados });
}

export { registrarManifestacaoPublica };
