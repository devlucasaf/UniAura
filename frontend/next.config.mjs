/** @type {import('next').NextConfig} */
const nextConfig = {
  basePath: "/uniaura/app",
  // --- URLS ANTIGAS DO SITE ---
  async redirects() {
    return [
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
