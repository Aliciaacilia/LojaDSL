package com.uepb.compiler;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

// Guarda os erros encontrados, com linha e coluna, e com a mensagem em português
public class ErroListener extends BaseErrorListener {

    private final String tipo; // "léxico" ou "sintático"
    private final List<String> erros = new ArrayList<>();

    public ErroListener(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object simbolo,
            int linha, int coluna, String mensagem, RecognitionException e) {

        // Quando falta algo (ex.: ';'), aponta a linha onde deveria estar,
        // e não a linha do comando seguinte
        if (mensagem.startsWith("missing") && recognizer instanceof Parser parser) {
            var anterior = parser.getTokenStream().LT(-1);
            if (anterior != null) {
                linha = anterior.getLine();
                coluna = anterior.getCharPositionInLine() + anterior.getText().length();
            }
        }

        erros.add("Erro %s [linha %d, coluna %d]: %s"
            .formatted(tipo, linha, coluna + 1, traduzir(mensagem)));
    }

    private String traduzir(String mensagem) {
        return mensagem
            .replace("token recognition error at: ", "símbolo não reconhecido: ")
            .replace("no viable alternative at input ", "comando inválido perto de ")
            .replace("mismatched input ", "não era esperado ")
            .replace("extraneous input ", "não era esperado ")
            .replace("missing ", "faltou ")
            .replace(" expecting ", "; esperado: ")
            .replace(" at ", " antes de ")
            .replace("<EOF>", "fim do arquivo");
    }

    // Se houver erros, interrompe o programa mostrando todos eles
    public void verificar() {
        if (!erros.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", erros));
        }
    }
}