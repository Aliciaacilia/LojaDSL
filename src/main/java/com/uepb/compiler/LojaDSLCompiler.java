package com.uepb.compiler;

import java.io.File;
import java.io.IOException;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.uepb.LojaDSLLexer;
import com.uepb.LojaDSLParser;
import com.uepb.gui.GuiVizualizerTask;
import com.uepb.interfaces.CompilerEngine;

public class LojaDSLCompiler implements CompilerEngine {

    @Override
    public void execute(File input, File output, boolean verbose) throws IOException {
        // 1. Lê o arquivo .loja
        var texto = CharStreams.fromPath(input.toPath());

        // 2. Análise léxica: separa o texto em tokens
        var lexer = new LojaDSLLexer(texto);
        var tokens = new CommonTokenStream(lexer);

        // 3. Análise sintática: confere a estrutura e monta a árvore
        var parser = new LojaDSLParser(tokens);
        var arvore = parser.programa();

        if (parser.getNumberOfSyntaxErrors() > 0) {
            throw new IllegalArgumentException("Programa com erro de sintaxe.");
        }

        System.out.println("Programa lido com sucesso.");

        // 4. Mostra a árvore quando o programa roda com -v
        if (verbose) {
            new GuiVizualizerTask(parser, arvore).run();
        }
    }
}