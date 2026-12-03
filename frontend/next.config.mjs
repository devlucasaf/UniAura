const emDesenvolvimento = process.env.NODE_ENV === "development";

// --- POLÍTICA DE SEGURANÇA DE CONTEÚDO ---
// Sem nonce, de propósito: com nonce todas as páginas viram renderização dinâmica e o site público deixa de ser estático.
// O 'unsafe-inline' em script-src existe por causa dos scripts de inicialização do próprio Next e do script do tema (layout.js);
// por isso esta política NÃO barra um script injetado. O que ela faz é limitar o estrago de um XSS: o fetch só pode falar com a própria
// origem e o viacep (connect-src); imagens e formulários só vão para a própria origem; ninguém pode embutir o site (frame-ancestors); <object> e <base> ficam fora.
function montarPoliticaDeConteudo() {
  const scripts = ["'self'", "'unsafe-inline'"];
  const conexoes = ["'self'", "https://viacep.com.br"];
  const diretivas = [];

  // --- O MODO DE DESENVOLVIMENTO USA eval (STACKS DE ERRO) E WEBSOCKET (RECARGA AO VIVO) ---
  if (emDesenvolvimento) {
    scripts.push("'unsafe-eval'");
    conexoes.push("ws://localhost:*");
  }

  diretivas.push("default-src 'self'");
  diretivas.push(`script-src ${scripts.join(" ")}`);
  diretivas.push("style-src 'self' 'unsafe-inline'");
  diretivas.push("img-src 'self' data: blob:");
  diretivas.push("font-src 'self' data:");
  diretivas.push(`connect-src ${conexoes.join(" ")}`);
  diretivas.push("object-src 'none'");
  diretivas.push("base-uri 'self'");
  diretivas.push("form-action 'self'");
  diretivas.push("frame-ancestors 'none'");

  // --- FORÇAR HTTPS SÓ FORA DO DESENVOLVIMENTO, ONDE O SITE RODA EM http://localhost ---
  if (!emDesenvolvimento) {
    diretivas.push("upgrade-insecure-requests");
  }

  return diretivas.join("; ");
}

// --- CABEÇALHOS DE SEGURANÇA ENVIADOS EM TODAS AS PÁGINAS ---
function montarCabecalhosDeSeguranca() {
  const cabecalhos = [
    { key: "Content-Security-Policy", value: montarPoliticaDeConteudo() },
    { key: "X-Content-Type-Options", value: "nosniff" },
    { key: "X-Frame-Options", value: "DENY" },
    { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
    { key: "Permissions-Policy", value: "camera=(), microphone=(), geolocation=(), payment=()" },
    { key: "Cross-Origin-Opener-Policy", value: "same-origin" }
  ];

  // --- O HSTS SÓ VALE EM HTTPS; O NAVEGADOR O IGNORA EM http://localhost, MAS NÃO O ENVIAMOS NO DESENVOLVIMENTO ---
  if (!emDesenvolvimento) {
    cabecalhos.push({ key: "Strict-Transport-Security", value: "max-age=31536000; includeSubDomains" });
  }

  return cabecalhos;
}

/** @type {import('next').NextConfig} */
const nextConfig = {
  basePath: "/uniaura/app",
  // --- SEM O CABEÇALHO X-Powered-By, QUE SÓ ANUNCIA O FRAMEWORK ---
  poweredByHeader: false,
  async headers() {
    return [{ source: "/:path*", headers: montarCabecalhosDeSeguranca() }];
  },
  // --- URLS ANTIGAS DO SITE ---
  async redirects() {
    return [
      { source: "/sistemas/:resto*", destination: "/seguranca/:resto*", permanent: true },
      { source: "/login", destination: "/seguranca/login", permanent: true },
      { source: "/:area(admin|secretaria|professor|coordenacao|biblioteca|financeiro|responsavel|portal-do-aluno)/login", destination: "/seguranca/login", permanent: true },
      { source: "/web/sobre/premios-e-rankings", destination: "/web/a-universidade/sobre/premios-e-ranking", permanent: true },
      { source: "/web/sobre/:resto*", destination: "/web/a-universidade/sobre/:resto*", permanent: true },
      { source: "/web/institucional/:resto*", destination: "/web/a-universidade/institucional/:resto*", permanent: true },
      { source: "/web/privacidade", destination: "/web/a-universidade/institucional/politica-de-privacidade", permanent: true },
      { source: "/web/graduacao/cursos", destination: "/web/cursos/graduacao-presencial", permanent: true },
      { source: "/web/matriculas", destination: "/web/alunos/matriculas", permanent: true },
      { source: "/web/termos-processo-seletivo", destination: "/web/alunos/termos-processo-seletivo", permanent: true },
      { source: "/portal-do-aluno/:tema(academico|biblioteca|carreiras|matricula|parcerias|secretaria-virtual|financeiro)/:resto*", destination: "/portal-do-aluno/dashboard/:tema/:resto*", permanent: true },
      { source: "/portal-do-aluno/:tema(carreiras|matricula|parcerias|financeiro)", destination: "/portal-do-aluno/dashboard/:tema", permanent: true },
      { source: "/web/:tema(tecnologia|engenharias|saude|negocios|humanas|artes)/:curso", destination: "/web/cursos/graduacao-presencial/:tema/:curso", permanent: true },
    ];
  },
  async rewrites() {
    return [
      // --- PROXY PARA A API DO SPRING BOOT, EQUIVALENTE AO server.proxy DO VITE ANTIGO ---
      {
        source: "/api/:path*",
        destination: "http://localhost:8080/api/:path*",
      },
    ];
  },
};

export default nextConfig;
