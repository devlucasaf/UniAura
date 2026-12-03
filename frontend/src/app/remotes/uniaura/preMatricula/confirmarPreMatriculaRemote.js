import { api } from "@/lib/api";

// --- CONSOME POST /confirmarPreMatricula.v1 (PÚBLICO) ---
function confirmarPreMatricula(dados) {
    return api("/uniaura/confirmarPreMatricula.v1", { metodo: "POST", corpo: dados });
}

export { confirmarPreMatricula };
