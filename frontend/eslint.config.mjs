import { defineConfig, globalIgnores } from "eslint/config";
import nextVitals from "eslint-config-next/core-web-vitals";

// --- ARQUIVOS ESPECIAIS DO NEXT, QUE EXIGEM export default ---
const ARQUIVOS_COM_EXPORT_PADRAO = [
  "**/page.js",
  "**/layout.js",
  "**/template.js",
  "**/error.js",
  "**/global-error.js",
  "**/loading.js",
  "**/not-found.js",
  "**/default.js",
  "**/route.js",
  "**/*.config.mjs",
  "**/*.config.js",
];

const eslintConfig = defineConfig([
  ...nextVitals,
  // --- REGRAS DO MANUAL DA CLOUDSUPPORT PARA O FRONTEND ---
  // Tudo como "warn": os desvios atuais aparecem sem bloquear o CI. Cada regra vira "error" quando o
  // módulo correspondente estiver corrigido (Fases 8 e 9 do prompt de melhorias).
  {
    files: ["src/**/*.{js,jsx}"],
    rules: {
      eqeqeq: ["warn", "always"],
      "no-alert": "warn",
      indent: ["warn", 4, { SwitchCase: 1 }],
      "no-restricted-syntax": [
        "warn",
        {
          selector: "AwaitExpression",
          message: "O manual prefere .then/.catch a async/await (veja a Fase 9.1).",
        },
      ],
      "import/no-default-export": "warn",
      // --- HTML CRU NA TELA É A PORTA DO XSS: TODO USO PRECISA DE UMA EXCEÇÃO COMENTADA QUE EXPLIQUE DE ONDE VEM O CONTEÚDO ---
      "react/no-danger": "error",
      // --- REGRA NOVA DO eslint-config-next 16 (React Compiler): 18 telas antigas chamam setState dentro do useEffect; vira erro na Fase 8.5 ---
      "react-hooks/set-state-in-effect": "warn",
    },
  },
  {
    files: ARQUIVOS_COM_EXPORT_PADRAO,
    rules: {
      "import/no-default-export": "off",
    },
  },
  globalIgnores([
    // Default ignores of eslint-config-next:
    ".next/**",
    "out/**",
    "build/**",
    "next-env.d.ts",
  ]),
]);

export default eslintConfig;
