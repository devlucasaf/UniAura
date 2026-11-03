import { api } from "@/lib/api";

// --- CONSOME GET /consultarMinhaGradeHoraria.v1 ---
function consultarMinhaGradeHoraria() {
    return api("/uniaura/consultarMinhaGradeHoraria.v1");
}

export { consultarMinhaGradeHoraria };
