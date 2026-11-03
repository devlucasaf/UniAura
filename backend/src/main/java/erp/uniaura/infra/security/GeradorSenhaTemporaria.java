package erp.uniaura.infra.security;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class GeradorSenhaTemporaria {

    private static final String MAIUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnpqrstuvwxyz";
    private static final String NUMEROS = "23456789";
    private static final String ESPECIAIS = "!@#$%*";
    private static final String TODOS = MAIUSCULAS + MINUSCULAS + NUMEROS + ESPECIAIS;

    private static final int TAMANHO = 10;

    private final SecureRandom random = new SecureRandom();

    // --- GERA UMA SENHA ALEATÓRIA COM AO MENOS UM CARACTERE DE CADA TIPO ---
    public String gerarSenhaAleatoria() {
        StringBuilder senha = new StringBuilder(TAMANHO);
        senha.append(sortearCaractereConjunto(MAIUSCULAS));
        senha.append(sortearCaractereConjunto(MINUSCULAS));
        senha.append(sortearCaractereConjunto(NUMEROS));
        senha.append(sortearCaractereConjunto(ESPECIAIS));

        for (int i = senha.length(); i < TAMANHO; i++) {
            senha.append(sortearCaractereConjunto(TODOS));
        }

        return embaralharCaracteres(senha.toString());
    }

    // --- SORTEIA UM CARACTERE DE UM CONJUNTO ---
    private char sortearCaractereConjunto(String conjunto) {
        return conjunto.charAt(random.nextInt(conjunto.length()));
    }

    // --- EMBARALHA OS CARACTERES PARA NÃO FIXAR A ORDEM DOS TIPOS ---
    private String embaralharCaracteres(String texto) {
        char[] caracteres = texto.toCharArray();
        for (int i = caracteres.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = caracteres[i];
            caracteres[i] = caracteres[j];
            caracteres[j] = tmp;
        }
        return new String(caracteres);
    }
}

