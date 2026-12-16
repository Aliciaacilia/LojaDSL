package com.uepb.compiler;

import java.io.File;
import java.io.IOException;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.uepb.LojaDSLLexer;
import com.uepb.LojaDSLParser;
import com.uepb.gui.GuiVizualizerTask;
import com.uepb.interfaces.CompilerEngine;
import com.uepb.interpretador.InterpretadorLojaDSL;
import com.uepb.semantico.AnalisadorSemantico;
import com.uepb.semantico.TabelaSimbolos;

public class LojaDSLCompiler implements CompilerEngine {

    @Override
    public void execute(File input, File output, boolean verbose) throws IOException {
        // 1. Lê o arquivo .loja
        var texto = CharStreams.fromPath(input.toPath());

        // 2. Análise léxica: separa o texto em tokens
        var errosLexicos = new ErroListener("léxico");
        var lexer = new LojaDSLLexer(texto);
        lexer.removeErrorListeners();
        lexer.addErrorListener(errosLexicos);
        var tokens = new CommonTokenStream(lexer);
        tokens.fill();
        errosLexicos.verificar();

        // 3. Análise sintática: confere a estrutura e monta a árvore
        var errosSintaticos = new ErroListener("sintático");
        var parser = new LojaDSLParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(errosSintaticos);
        var arvore = parser.programa();
        errosSintaticos.verificar();

        System.out.println("Programa lido com sucesso.");

        // 4. Análise semântica: tabela de símbolos e checagem de tipos
        var tabela = new TabelaSimbolos();
        var semantico = new AnalisadorSemantico(tabela);
        semantico.visit(arvore);
        semantico.verificar();

        // 5. Backend / Interpretador: executa a árvore na mesma tabela de símbolos
        new InterpretadorLojaDSL(tabela).visit(arvore);

        // 6. Mostra a árvore quando o programa roda com -v
        if (verbose) {
            new GuiVizualizerTask(parser, arvore).run();
        }
    }
}
