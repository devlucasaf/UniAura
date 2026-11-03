"use client";

import { useState }                       from "react";
import { InputNumber }                    from "primereact/inputnumber";
import { CATEGORIAS, HORAS_EXIGIDAS }     from "@/data/atividadesComplementares";

// --- APROVEITA AS HORAS DE CADA CATEGORIA ATÉ O LIMITE E MOSTRA QUANTO FALTA PARA AS 140 ---
export default function SimuladorDeHoras() {
    const [horas, setHoras] = useState(() => Object.fromEntries(CATEGORIAS.map((categoria) => [categoria.id, 0])));

    const aproveitadas = (categoria) => Math.min(horas[categoria.id] ?? 0, categoria.limite);
    const total = Math.min(HORAS_EXIGIDAS, CATEGORIAS.reduce((soma, categoria) => soma + aproveitadas(categoria), 0));
    const faltam = HORAS_EXIGIDAS - total;
    const percentual = Math.round((total / HORAS_EXIGIDAS) * 100);

    return (
        <div className="site-card ua-card ua-simulador">
            <div className="ua-simulador__campos">
                {CATEGORIAS.map((categoria) => (
                    <div key={categoria.id} className="field">
                        <label htmlFor={`simulador-${categoria.id}`}>
                            {categoria.nome} <small className="muted">(limite {categoria.limite} h)</small>
                        </label>
                        <InputNumber
                            inputId={`simulador-${categoria.id}`}
                            min={0}
                            max={999}
                            suffix=" h"
                            value={horas[categoria.id]}
                            onValueChange={(evento) => setHoras({ ...horas, [categoria.id]: evento.value ?? 0 })}
                        />
                        {(horas[categoria.id] ?? 0) > categoria.limite && (
                            <small className="muted">Só {categoria.limite} h serão aproveitadas.</small>
                        )}
                    </div>
                ))}
            </div>

            <div className="ua-simulador__resultado" aria-live="polite">
                <div className="ua-simulador__barra" role="progressbar" aria-valuemin={0} aria-valuemax={HORAS_EXIGIDAS}
                        aria-valuenow={total} aria-label="Progresso das horas de atividades complementares">
                    <div className="ua-simulador__preenchimento" style={{ width: `${percentual}%` }} />
                </div>

                <p>
                    <strong>{total} h</strong> aproveitadas de {HORAS_EXIGIDAS} h ({percentual}%).
                    {faltam > 0
                        ? <> Faltam <strong>{faltam} h</strong>.</>
                        : <> Você completaria as horas exigidas.</>}
                </p>
            </div>
        </div>
    );
}
