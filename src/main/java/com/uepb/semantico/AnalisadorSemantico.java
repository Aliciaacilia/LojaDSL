package com.uepb.semantico;

import java.util.ArrayList;
import java.util.List;

import com.uepb.LojaDSLBaseVisitor;
import com.uepb.LojaDSLParser;

public class AnalisadorSemantico extends LojaDSLBaseVisitor<String> {

    private final TabelaSimbolos tabela;
    private final List<String> erros = new ArrayList<>();

    public AnalisadorSemantico(TabelaSimbolos tabela) {
        this.tabela = tabela;
    }

    public void verificar() {
        if (!erros.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", erros));
        }
    }

    private void addErro(int linha, String mensagem) {
        erros.add("Erro semântico [linha %d]: %s".formatted(linha, mensagem));
    }

    private boolean compativel(String alvo, String origem) {
        if (origem == null || alvo == null) {
            return false;
        }
        if (alvo.equals(origem)) {
            return true;
        }
        return alvo.equals("float") && origem.equals("int");
    }

    @Override
    public String visitDeclaracao(LojaDSLParser.DeclaracaoContext ctx) {
        String tipo = ctx.tipo().getText();
        String nome = ctx.ID().getText();
        String tipoExpr = visit(ctx.expressao());

        if (!tabela.declarar(nome, tipo, null)) {
            addErro(ctx.getStart().getLine(), "variável '" + nome + "' já foi declarada.");
        } else if (!compativel(tipo, tipoExpr)) {
            addErro(ctx.getStart().getLine(),
                "não é possível atribuir valor do tipo '" + tipoExpr + "' à variável '" + nome + "' do tipo '" + tipo + "'.");
        }
        return null;
    }

    @Override
    public String visitAtribuicao(LojaDSLParser.AtribuicaoContext ctx) {
        String nome = ctx.ID().getText();
        String tipoExpr = visit(ctx.expressao());
        TabelaSimbolos.Simbolo simbolo = tabela.obter(nome);

        if (simbolo == null) {
            addErro(ctx.getStart().getLine(), "variável '" + nome + "' não foi declarada.");
        } else if (!compativel(simbolo.tipo, tipoExpr)) {
            addErro(ctx.getStart().getLine(),
                "tipo incompatível na atribuição de '" + nome + "': esperado '" + simbolo.tipo + "', encontrado '" + tipoExpr + "'.");
        }
        return null;
    }

    @Override
    public String visitCondicional(LojaDSLParser.CondicionalContext ctx) {
        String tipoCond = visit(ctx.expressao());
        if (tipoCond != null && !tipoCond.equals("boolean")) {
            addErro(ctx.expressao().getStart().getLine(),
                "condição do 'if' deve ser booleana, mas recebeu '" + tipoCond + "'.");
        }
        for (LojaDSLParser.BlocoContext bloco : ctx.bloco()) {
            visit(bloco);
        }
        return null;
    }

    @Override
    public String visitRepeticao(LojaDSLParser.RepeticaoContext ctx) {
        String tipoCond = visit(ctx.expressao());
        if (tipoCond != null && !tipoCond.equals("boolean")) {
            addErro(ctx.expressao().getStart().getLine(),
                "condição do 'while' deve ser booleana, mas recebeu '" + tipoCond + "'.");
        }
        visit(ctx.bloco());
        return null;
    }

    @Override
    public String visitCmdCobrar(LojaDSLParser.CmdCobrarContext ctx) {
        String tipoExpr = visit(ctx.expressao());
        if (tipoExpr != null && !tipoExpr.equals("int") && !tipoExpr.equals("float")) {
            addErro(ctx.expressao().getStart().getLine(),
                "comando 'cobrar' espera valor numérico ('int' ou 'float'), mas recebeu '" + tipoExpr + "'.");
        }
        return null;
    }

    @Override
    public String visitCmdAlerta(LojaDSLParser.CmdAlertaContext ctx) {
        visit(ctx.expressao());
        return null;
    }

    @Override
    public String visitExpressao(LojaDSLParser.ExpressaoContext ctx) {
        if (ctx.INT() != null) {
            return "int";
        }
        if (ctx.FLOAT() != null) {
            return "float";
        }
        if (ctx.STRING() != null) {
            return "string";
        }
        if (ctx.ID() != null) {
            String nome = ctx.ID().getText();
            TabelaSimbolos.Simbolo simbolo = tabela.obter(nome);
            if (simbolo == null) {
                addErro(ctx.getStart().getLine(), "variável '" + nome + "' não foi declarada.");
                return null;
            }
            return simbolo.tipo;
        }
        if (ctx.expressao().size() == 1) {
            return visit(ctx.expressao(0));
        }

        String esq = visit(ctx.expressao(0));
        String dir = visit(ctx.expressao(1));
        String op = ctx.op.getText();

        if (esq == null || dir == null) {
            return null;
        }

        if (op.equals(">") || op.equals("<") || op.equals(">=") || op.equals("<=")) {
            boolean esqNum = esq.equals("int") || esq.equals("float");
            boolean dirNum = dir.equals("int") || dir.equals("float");
            if (!esqNum || !dirNum) {
                addErro(ctx.getStart().getLine(),
                    "operador '" + op + "' exige valores numéricos, mas recebeu '" + esq + "' e '" + dir + "'.");
            }
            return "boolean";
        }

        if (op.equals("==") || op.equals("!=")) {
            boolean ambosNum = (esq.equals("int") || esq.equals("float")) && (dir.equals("int") || dir.equals("float"));
            if (!esq.equals(dir) && !ambosNum) {
                addErro(ctx.getStart().getLine(),
                    "não é possível comparar '" + esq + "' com '" + dir + "' usando '" + op + "'.");
            }
            return "boolean";
        }

        // Operadores aritméticos: +, -, *, /
        if (esq.equals("string") || dir.equals("string")) {
            addErro(ctx.getStart().getLine(),
                "operação aritmética '" + op + "' não suportada para tipo 'string'.");
            return null;
        }

        if (esq.equals("float") || dir.equals("float")) {
            return "float";
        }
        return "int";
    }
}
