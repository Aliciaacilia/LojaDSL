package com.uepb.semantico;

import java.util.HashMap;
import java.util.Map;

public class TabelaSimbolos {

    public static class Simbolo {
        public final String tipo;
        public Object valor;

        public Simbolo(String tipo, Object valor) {
            this.tipo = tipo;
            this.valor = valor;
        }
    }

    private final Map<String, Simbolo> simbolos = new HashMap<>();

    public boolean existe(String nome) {
        return simbolos.containsKey(nome);
    }

    public boolean declarar(String nome, String tipo, Object valor) {
        if (simbolos.containsKey(nome)) {
            return false;
        }
        simbolos.put(nome, new Simbolo(tipo, valor));
        return true;
    }

    public Simbolo obter(String nome) {
        return simbolos.get(nome);
    }

    public boolean atualizar(String nome, Object valor) {
        Simbolo s = simbolos.get(nome);
        if (s == null) {
            return false;
        }
        s.valor = valor;
        return true;
    }
}
