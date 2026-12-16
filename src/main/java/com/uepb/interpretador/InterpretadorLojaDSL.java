package com.uepb.interpretador;

import com.uepb.LojaDSLBaseVisitor;
import com.uepb.LojaDSLParser;
import com.uepb.semantico.TabelaSimbolos;

public class InterpretadorLojaDSL extends LojaDSLBaseVisitor<Object> {

    private final TabelaSimbolos tabela;

    public InterpretadorLojaDSL(TabelaSimbolos tabela) {
        this.tabela = tabela;
    }

    private double paraDouble(Object valor) {
        if (valor instanceof Integer i) {
            return i.doubleValue();
        }
        if (valor instanceof Double d) {
            return d;
        }
        throw new IllegalStateException("Valor não numérico: " + valor);
    }

        @Override
    public Object visitDeclaracao(LojaDSLParser.DeclaracaoContext ctx) {
        String tipo = ctx.tipo().getText();
        String nome = ctx.ID().getText();
        Object valor = visit(ctx.expressao());

        if (tipo.equals("float") && valor instanceof Integer i) {
            valor = i.doubleValue();
        }

        if (tabela.existe(nome)) {
            tabela.atualizar(nome, valor);
        } else {
            tabela.declarar(nome, tipo, valor);
        }
        return null;
    }


    @Override
    public Object visitAtribuicao(LojaDSLParser.AtribuicaoContext ctx) {
        String nome = ctx.ID().getText();
        Object valor = visit(ctx.expressao());
        TabelaSimbolos.Simbolo simbolo = tabela.obter(nome);

        if (simbolo.tipo.equals("float") && valor instanceof Integer i) {
            valor = i.doubleValue();
        }

        tabela.atualizar(nome, valor);
        return null;
    }

    @Override
    public Object visitCondicional(LojaDSLParser.CondicionalContext ctx) {
        Boolean condicao = (Boolean) visit(ctx.expressao());
        if (Boolean.TRUE.equals(condicao)) {
            visit(ctx.bloco(0));
        } else if (ctx.bloco().size() > 1) {
            visit(ctx.bloco(1));
        }
        return null;
    }

    @Override
    public Object visitRepeticao(LojaDSLParser.RepeticaoContext ctx) {
        while (Boolean.TRUE.equals(visit(ctx.expressao()))) {
            visit(ctx.bloco());
        }
        return null;
    }

    @Override
    public Object visitCmdCobrar(LojaDSLParser.CmdCobrarContext ctx) {
        Object valor = visit(ctx.expressao());
        System.out.println("[COBRAR] R$ " + valor);
        return null;
    }

    @Override
    public Object visitCmdAlerta(LojaDSLParser.CmdAlertaContext ctx) {
        Object msg = visit(ctx.expressao());
        System.out.println("[ALERTA] " + msg);
        return null;
    }

    @Override
    public Object visitExpressao(LojaDSLParser.ExpressaoContext ctx) {
        if (ctx.INT() != null) {
            return Integer.parseInt(ctx.INT().getText());
        }
        if (ctx.FLOAT() != null) {
            return Double.parseDouble(ctx.FLOAT().getText());
        }
        if (ctx.STRING() != null) {
            String raw = ctx.STRING().getText();
            return raw.substring(1, raw.length() - 1);
        }
        if (ctx.ID() != null) {
            return tabela.obter(ctx.ID().getText()).valor;
        }
        if (ctx.expressao().size() == 1) {
            return visit(ctx.expressao(0));
        }

        Object esq = visit(ctx.expressao(0));
        Object dir = visit(ctx.expressao(1));
        String op = ctx.op.getText();

        return switch (op) {
            case ">" -> paraDouble(esq) > paraDouble(dir);
            case "<" -> paraDouble(esq) < paraDouble(dir);
            case ">=" -> paraDouble(esq) >= paraDouble(dir);
            case "<=" -> paraDouble(esq) <= paraDouble(dir);
            case "==" -> esq.equals(dir);
            case "!=" -> !esq.equals(dir);
            case "+" -> {
                if (esq instanceof Integer a && dir instanceof Integer b) {
                    yield a + b;
                }
                yield paraDouble(esq) + paraDouble(dir);
            }
            case "-" -> {
                if (esq instanceof Integer a && dir instanceof Integer b) {
                    yield a - b;
                }
                yield paraDouble(esq) - paraDouble(dir);
            }
            case "*" -> {
                if (esq instanceof Integer a && dir instanceof Integer b) {
                    yield a * b;
                }
                yield paraDouble(esq) * paraDouble(dir);
            }
            case "/" -> paraDouble(esq) / paraDouble(dir);
            default -> throw new IllegalArgumentException("Operador desconhecido: " + op);
        };
    }
}
