// --- HORAS DE ATIVIDADES COMPLEMENTARES EXIGIDAS EM TODOS OS CURSOS DE GRADUAÇÃO ---
export const HORAS_EXIGIDAS = 140;

// --- CATEGORIAS E O LIMITE DE HORAS APROVEITADAS EM CADA UMA ---
export const CATEGORIAS = [
    {
        id: "ensino",
        nome: "Ensino",
        icone: "pi pi-book",
        descricao: "Monitoria, cursos livres, disciplinas extras e oficinas.",
        limite: 60
    },
    {
        id: "pesquisa",
        nome: "Pesquisa",
        icone: "pi pi-search",
        descricao: "Iniciação científica, grupos de estudo e publicação de trabalhos.",
        limite: 60
    },
    {
        id: "extensao",
        nome: "Extensão",
        icone: "pi pi-users",
        descricao: "Projetos e ações que levam o conhecimento para a comunidade.",
        limite: 60
    },
    {
        id: "eventos",
        nome: "Eventos",
        icone: "pi pi-ticket",
        descricao: "Palestras, congressos, seminários e semanas acadêmicas.",
        limite: 40
    },
    {
        id: "cultura",
        nome: "Cultura e arte",
        icone: "pi pi-palette",
        descricao: "Teatro, música, exposições, cinema e produção artística.",
        limite: 30
    },
    {
        id: "voluntariado",
        nome: "Voluntariado",
        icone: "pi pi-heart",
        descricao: "Ações sociais e trabalho voluntário em organizações.",
        limite: 30
    }
];
