import { apagarSessaoDoNavegador } from "@/lib/sessao";

const BASE_API = "/uniaura/app/api";

// --- ENDPOINTS EM QUE UM 401 NÃO SIGNIFICA "SESSÃO EXPIRADA" (LOGIN, RECUPERAÇÃO) OU QUE SÃO A PRÓPRIA RENOVAÇÃO: NUNCA TENTAM RENOVAR ---
const CAMINHOS_SEM_RENOVACAO = [
    "/uniaura/autenticarUsuario.v1",
    "/uniaura/renovarToken.v1",
    "/uniaura/solicitarRecuperacaoDeSenha.v1",
    "/uniaura/redefinirSenha.v1"
];

let processamentoReferencia = null;
let renovacaoEmAndamento = null;

// --- REGISTRA O ProcessingContext PARA ESTA FUNÇÃO PODER SINALIZAR O ProcessingIndicator ---
export function registrarProcessing(processing) {
    processamentoReferencia = processing;
}

// --- APAGA A SESSÃO E, FORA DA TELA DE LOGIN, LEVA O USUÁRIO PARA O LOGIN ÚNICO ---
function encerrarSessaoEVoltarAoLogin() {
    apagarSessaoDoNavegador();

    if (typeof window !== "undefined" && !window.location.pathname.endsWith("/login")) {
        window.location.href = "/uniaura/app/seguranca/login";
    }
}

// --- RENOVA O ACCESS TOKEN COM O REFRESH TOKEN; DEVOLVE O TOKEN NOVO OU null SE A SESSÃO NÃO PODE MAIS SER RENOVADA ---
async function renovar(tokenQueFalhou) {
    // --- OUTRA ABA OU OUTRA CHAMADA JÁ RENOVOU ENQUANTO ESPERÁVAMOS O BLOQUEIO: USA O TOKEN NOVO, SEM GASTAR MAIS UM REFRESH ---
    const atual = localStorage.getItem("token");
    if (atual && atual !== tokenQueFalhou) {
        return atual;
    }

    const refreshToken = localStorage.getItem("refreshToken");
    if (!refreshToken) {
        return null;
    }

    try {
        const resposta = await fetch(`${BASE_API}/uniaura/renovarToken.v1`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ refreshToken })
        });

        if (!resposta.ok) {
            return null;
        }

        const dados = await resposta.json();
        if (!dados?.token || !dados?.refreshToken) {
            return null;
        }

        localStorage.setItem("token", dados.token);
        localStorage.setItem("refreshToken", dados.refreshToken);

        return dados.token;
    } catch {
        return null;
    }
}

// --- UMA RENOVAÇÃO POR VEZ, EM TODAS AS ABAS ---
// O refresh token é de USO ÚNICO (rotação): duas renovações simultâneas com o mesmo refresh seriam lidas pelo servidor
// como REUSO e encerrariam todas as sessões. Por isso as chamadas da mesma aba dividem a mesma promessa, e as abas se
// revezam pelo Web Locks (quando o navegador tem).
function renovarSessao(tokenQueFalhou) {
    if (!renovacaoEmAndamento) {
        const executar = () => renovar(tokenQueFalhou);

        if (typeof navigator !== "undefined" && navigator.locks) {
            renovacaoEmAndamento = navigator.locks.request("uniaura-renovacao-de-sessao", executar);
        } else {
            renovacaoEmAndamento = executar();
        }

        renovacaoEmAndamento = renovacaoEmAndamento.finally(() => {
            renovacaoEmAndamento = null;
        });
    }

    return renovacaoEmAndamento;
}

// --- CHAMA A API ANEXANDO O ACCESS TOKEN DA SESSÃO QUANDO HOUVER; SE ELE EXPIROU (401), RENOVA E REPETE A CHAMADA UMA VEZ ---
export async function api(caminho, { metodo = "GET", corpo, cabecalhos = {}, multipart = false } = {}) {
    const opcoes = {
        method: metodo,
        headers: {
            ...cabecalhos
        }
    };

    if (corpo !== undefined && corpo !== null) {
        if (multipart) {
            opcoes.body = corpo;
        } else {
            opcoes.headers["Content-Type"] = "application/json";
            opcoes.body = JSON.stringify(corpo);
        }
    }

    const enviar = (token) => {
        const cabecalhosDaChamada = { ...opcoes.headers };

        if (token) {
            cabecalhosDaChamada.Authorization = `Bearer ${token}`;
        }

        return fetch(`${BASE_API}${caminho}`, { ...opcoes, headers: cabecalhosDaChamada });
    };

    processamentoReferencia?.notifyStart();
    try {
        const tokenUsado = typeof window !== "undefined" ? localStorage.getItem("token") : null;
        let resposta = await enviar(tokenUsado);

        if (resposta.status === 401 && tokenUsado && !CAMINHOS_SEM_RENOVACAO.includes(caminho.split("?")[0])) {
            const tokenNovo = await renovarSessao(tokenUsado);

            if (tokenNovo) {
                resposta = await enviar(tokenNovo);
            }
        }

        const texto = await resposta.text();

        if (resposta.status === 401) {
            let mensagem = "Sessão expirada. Faça login novamente.";

            try {
                mensagem = (texto && JSON.parse(texto).message) || mensagem;
            } catch {
                // --- CORPO QUE NÃO É JSON: FICA A MENSAGEM PADRÃO ---
            }

            encerrarSessaoEVoltarAoLogin();
            throw new Error(mensagem);
        }

        let dados = null;
        try {
            dados = texto ? JSON.parse(texto) : null;
        } catch {
            throw new Error(`Não foi possível comunicar com o servidor (resposta inesperada, código ${resposta.status}).`);
        }

        if (!resposta.ok) {
            const mensagensDosCampos = (dados?.fieldMessages || []).map((item) => item.message).join(" ");

            throw new Error(mensagensDosCampos || (dados && (dados.message || dados.error)) || `Erro ${resposta.status}`);
        }

        return resposta.status === 204 ? null : dados;
    } finally {
        processamentoReferencia?.notifyEnd();
    }
}

// --- MONTA UMA QUERY STRING IGNORANDO VALORES VAZIOS ---
export function query(parametros) {
    const parametrosDaUrl = new URLSearchParams();
    Object.entries(parametros || {}).forEach(([chave, valor]) => {
        if (valor !== undefined && valor !== null && valor !== "") {
            parametrosDaUrl.append(chave, valor);
        }
    });
    const texto = parametrosDaUrl.toString();
    return texto ? `?${texto}` : "";
}

// --- MONTA O FORMDATA MULTIPART ---
export function corpoMultipart(dadosObjeto, arquivo, campoArquivo = "arquivo", campoDados = "dados") {
    const dadosDoFormulario = new FormData();
    dadosDoFormulario.append(campoDados, new Blob([JSON.stringify(dadosObjeto)], { type: "application/json" }));
    if (arquivo) {
        dadosDoFormulario.append(campoArquivo, arquivo);
    }
    return dadosDoFormulario;
}
