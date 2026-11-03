"use client";

// --- DIAS NA ORDEM DA SEMANA, COM O NOME EXIBIDO E O VALOR DO ENUM DO BACKEND ---
const DIAS = [
    {
        valor: "SEGUNDA",
        nome: "Segunda-feira",
        indice: 1
    },
    {
        valor: "TERCA",
        nome: "Terça-feira",
        indice: 2
    },
    {
        valor: "QUARTA",
        nome: "Quarta-feira",
        indice: 3
    },
    {
        valor: "QUINTA",
        nome: "Quinta-feira",
        indice: 4
    },
    {
        valor: "SEXTA",
        nome: "Sexta-feira",
        indice: 5
    },
    {
        valor: "SABADO",
        nome: "Sábado",
        indice: 6
    },
    {
        valor: "DOMINGO",
        nome: "Domingo",
        indice: 0
    }
];

// --- "19:00:00" VIRA "19:00" ---
const hora = (texto) => texto.slice(0, 5);

// --- TABELA SEMANAL COM AS AULAS REAIS DO ALUNO; AS COLUNAS SÃO OS HORÁRIOS QUE EXISTEM NAS AULAS ---
export default function TabelaDeGrade({ aulas }) {
    const horarios = [];

    aulas.forEach((aula) => {
        const faixa = `${hora(aula.horarioInicio)} – ${hora(aula.horarioFim)}`;

        if (!horarios.includes(faixa)) {
            horarios.push(faixa);
        }
    });
    horarios.sort();

    // --- SEGUNDA A SEXTA APARECEM SEMPRE; SÁBADO E DOMINGO SÓ QUANDO HÁ AULA ---
    const dias = DIAS.filter((dia) => dia.indice >= 1 && dia.indice <= 5 || aulas.some((aula) => aula.diaSemana === dia.valor));
    const hoje = new Date().getDay();

    return (
        <div className="ua-card ua-aluno-tabela-caixa">
            <table className="ua-aluno-tabela">
                <caption className="ua-sr-only">Disciplinas por dia da semana e horário</caption>
                <thead>
                    <tr>
                        <th scope="col">Dia</th>
                        {horarios.map((faixa) => (
                            <th key={faixa} scope="col">{faixa}</th>
                        ))}
                    </tr>
                </thead>
                <tbody>
                    {dias.map((dia) => (
                        <tr key={dia.valor} className={dia.indice === hoje ? "ua-aluno-hoje" : undefined}>
                            <th scope="row">
                                {dia.nome}
                                {dia.indice === hoje && <span className="ua-aluno-hoje-rotulo">hoje</span>}
                            </th>
                            {horarios.map((faixa) => {
                                const aula = aulas.find((item) => item.diaSemana === dia.valor && `${hora(item.horarioInicio)} – ${hora(item.horarioFim)}` === faixa);

                                return (
                                    <td key={faixa}>
                                        {aula ? (
                                            <div className="ua-aluno-aula">
                                                <strong>{aula.disciplinaNome}</strong>
                                                <small>{aula.sala ? `${aula.sala} · ` : ""}{aula.professorNome}</small>
                                            </div>
                                        ) : (
                                            <span className="ua-aluno-sem-aula" aria-label="Sem aula">—</span>
                                        )}
                                    </td>
                                );
                            })}
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}
