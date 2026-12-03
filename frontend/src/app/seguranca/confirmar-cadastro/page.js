"use client";

import { Suspense, useEffect, useState } from "react";
import Link                              from "next/link";
import { useSearchParams }               from "next/navigation";
import { Button }                        from "primereact/button";
import SiteChrome                        from "@/components/web/SiteChrome";
import { confirmarPreMatricula }         from "@/app/remotes/uniaura/preMatricula/confirmarPreMatriculaRemote";

// --- CONFIRMA O CADASTRO PELO LINK DO E-MAIL E MOSTRA O RA; SÓ DEPOIS DISSO O ACESSO FICA ATIVO ---
function Confirmacao() {
    const parametros = useSearchParams();
    const token = parametros.get("token");

    const [estado,    setEstado]    = useState(token ? "confirmando" : "invalido");
    const [resultado, setResultado] = useState(null);
    const [mensagem,  setMensagem]  = useState(token ? "" : "Link de confirmação inválido.");

    useEffect(() => {
        if (!token) {
            return;
        }

        let cancelado = false;

        confirmarPreMatricula({ token })
            .then((dados) => {
                if (!cancelado) {
                    setResultado(dados);
                    setEstado("confirmado");
                }
            })
            .catch((erro) => {
                if (!cancelado) {
                    setMensagem(erro?.message || "Não foi possível confirmar o cadastro.");
                    setEstado("invalido");
                }
            });

        return () => {
            cancelado = true;
        };
    }, [token]);

    return (
        <div className="grad-page">
            <main>
                <section className="grad-section site-auth-section">
                    <div className="grad-container site-auth-wrap">
                        <div className="site-auth-card">
                            <span className="grad-eyebrow">Cadastro</span>

                            {estado === "confirmando" && <p className="muted">Confirmando o seu cadastro...</p>}

                            {estado === "confirmado" && (
                                <>
                                    <h1>Cadastro confirmado!</h1>
                                    <p className="muted">
                                        Seu número de matrícula (RA) é <strong>{resultado.matriculaRA}</strong>.
                                        Entre no sistema com o e-mail institucional <strong>{resultado.email}</strong> e a senha que você cadastrou.
                                    </p>
                                    <Link href="/seguranca/login">
                                        <Button type="button" label="Ir para o login" icon="pi pi-sign-in" size="large" className="ua-botao-entrar" />
                                    </Link>
                                </>
                            )}

                            {estado === "invalido" && (
                                <>
                                    <h1>Não foi possível confirmar</h1>
                                    <p className="muted">{mensagem}</p>
                                    <Link href="/portal-do-aluno/cadastro">
                                        <Button type="button" label="Fazer o cadastro de novo" icon="pi pi-user-plus" outlined />
                                    </Link>
                                </>
                            )}
                        </div>
                    </div>
                </section>
            </main>
        </div>
    );
}

export default function ConfirmarCadastroPage() {
    return (
        <SiteChrome>
            <Suspense fallback={null}>
                <Confirmacao />
            </Suspense>
        </SiteChrome>
    );
}
