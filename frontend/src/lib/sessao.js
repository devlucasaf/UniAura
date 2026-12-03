// --- AVISO DE FIM DE SESSÃO; MÓDULO SEM IMPORTS PARA O auth.js E O api.js USAREM SEM IMPORTAÇÃO CIRCULAR ---
// Dados da sessão guardados em variável de módulo (caches de consulta) sobrevivem à navegação no navegador; sem este aviso,
// o próximo usuário que entrasse sem recarregar a página veria os dados do anterior.

const CHAVES_DA_SESSAO = ["token", "refreshToken", "user"];

// --- CHAVES QUE VERSÕES ANTERIORES GRAVAVAM E QUE NINGUÉM MAIS LÊ; SÃO APAGADAS JUNTO COM A SESSÃO ---
const CHAVES_ANTIGAS = ["usuarioId"];

const ouvintes = [];

// --- REGISTRA UMA FUNÇÃO A CHAMAR QUANDO A SESSÃO TERMINAR (LOGOUT, SESSÃO EXPIRADA OU TROCA DE USUÁRIO) ---
export function aoEncerrarSessao(ouvinte) {
    ouvintes.push(ouvinte);
}

// --- APAGA TUDO O QUE A SESSÃO GUARDOU NO NAVEGADOR E AVISA QUEM MANTÉM CACHE EM MEMÓRIA ---
export function apagarSessaoDoNavegador() {
    [...CHAVES_DA_SESSAO, ...CHAVES_ANTIGAS].forEach((chave) => localStorage.removeItem(chave));

    ouvintes.forEach((ouvinte) => ouvinte());
}
