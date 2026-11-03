// --- BLOCO "COMO É ESTUDAR A DISTÂNCIA" DA PÁGINA DE UM CURSO EAD ---
const ITENS = [
    {
        titulo: "Estude no seu ritmo",
        icone: "pi pi-clock",
        texto: "Aulas gravadas e materiais disponíveis no ambiente virtual, a qualquer hora."
    },
    {
        titulo: "Acompanhamento de perto",
        icone: "pi pi-comments",
        texto: "Tutores e professores tiram dúvidas e orientam os estudos."
    },
    {
        titulo: "Provas presenciais",
        icone: "pi pi-map-marker",
        texto: "As avaliações e as atividades práticas previstas no curso acontecem em polo presencial."
    },
    {
        titulo: "Mesmo diploma",
        icone: "pi pi-verified",
        texto: "O diploma de um curso reconhecido tem o mesmo valor, seja ele presencial ou a distância."
    }
];

export default function InformacoesEad() {
    return (
        <section className="grad-section" aria-labelledby="tituloInformacoesEad">
            <div className="grad-container">
                <div className="ua-ead__curso">
                    <span className="grad-eyebrow">Modalidade EAD</span>
                    <h2 id="tituloInformacoesEad">Como é estudar a distância</h2>

                    <div className="ua-ead__itens">
                        {ITENS.map((item) => (
                            <article key={item.titulo} className="site-card ua-card">
                                <span className="site-card-icon" aria-hidden="true">
                                    <i className={item.icone} />
                                </span>
                                <h3>{item.titulo}</h3>
                                <p className="muted">{item.texto}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </div>
        </section>
    );
}
