package org.example;

import java.util.ArrayList;
import java.util.List;

public class CalculatorBuggy {
    // "Estado interno simples"
    private String current = "0";
    private final List<Object> stack = new ArrayList<>(); // pares [número (Double), operador (String)]
    private String lastOp = null; // usado no '=' em sequência (BUG: não funciona direito)
    private boolean justEvaluated = false;

    // ======== Métodos "de exibição" (apenas para consulta de estado) ========
    public String getDisplayValue() {
        return current;
    }

    public String getDisplayExpr() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stack.size(); i++) {
            sb.append(stack.get(i));
            if (i < stack.size() - 1) sb.append(' ');
        }
        if (!justEvaluated) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(current);
        }
        String s = sb.toString().trim();
        return s.isEmpty() ? " " : s; // equivalente ao &nbsp; visual
    }

    // ======== Lógica interna ========
    private void updateDisplay() {
        // sem UI; mantido apenas para compatibilidade conceitual
    }

    private void pushNumber() {
        // Converte para Double e volta para String para "normalizar"
        // (BUG: pode introduzir 0.30000000000000004)
        try {
            stack.add(Double.parseDouble(current));
        } catch (NumberFormatException e) {
            // Se "current" estiver inválido, empilha 0 (comportamento simplificado)
            stack.add(0.0);
        }
        current = "0";
    }

    private double doCalcSequential() {
        // Avaliador SEQUENCIAL (BUG: ignora precedência correta)
        // Ex.: 2 + 3 * 4 => (2+3)=5; 5*4=20 (deveria ser 14)
        if (stack.isEmpty()) return 0.0;
        double acc = toDouble(stack.get(0));
        for (int i = 1; i < stack.size(); i += 2) {
            String op = String.valueOf(stack.get(i));
            double num = toDouble(stack.get(i + 1));
            switch (op) {
                case "+": acc = acc + num; break;
                case "-": acc = acc - num; break;
                case "*": acc = acc * num; break;
                case "/": acc = acc / num; break; // (BUG: divisão por zero vira Infinity)
                default:  break;
            }
        }
        return acc;
    }

    private double toDouble(Object o) {
        if (o instanceof Double) return (Double) o;
        try { return Double.parseDouble(String.valueOf(o)); }
        catch (Exception e) { return 0.0; }
    }

    // ======== Handlers públicos (equivalentes aos do JS) ========
    public void handleNumber(String d) {
        if (justEvaluated) { stack.clear(); justEvaluated = false; }
        if ("0".equals(current) && !".".equals(d)) current = "";
        current += d;
        updateDisplay();
    }

    public void handleDot() {
        // (BUG: permite múltiplos pontos no mesmo número após certas sequências)
        if (!current.contains(".")) {
            if ("0".equals(current)) current = "0.";
            else current += ".";
        } else {
            // BUG intencional: às vezes deixa passar
            if (current.endsWith("*") || current.endsWith("/")) current += ".";
        }
        updateDisplay();
    }

    public void handleOp(String op) {
        if (justEvaluated) { justEvaluated = false; }
        // Empilha número atual se necessário
        if (!"0".equals(current) || (!stack.isEmpty() && (stack.get(stack.size() - 1) instanceof String))) {
            pushNumber();
        }
        // Se o topo é operador, substitui
        if (!stack.isEmpty() && (stack.get(stack.size() - 1) instanceof String)) {
            stack.remove(stack.size() - 1);
        }
        stack.add(op);
        lastOp = op; // usado em '=' em cadeia (mas com bug)
        updateDisplay();
    }

    public void handleEq() {
        // Finaliza com o número corrente
        pushNumber();
        double result = doCalcSequential();
        current = String.valueOf(result);
        stack.clear();
        justEvaluated = true;
        updateDisplay();
    }

    public void handleClearAll() {
        // (BUG: não reseta lastOp, causando comportamentos estranhos depois)
        current = "0";
        stack.clear();
        updateDisplay();
    }

    public void handleClearEntry() {
        // CE limpa apenas o número corrente
        current = "0";
        updateDisplay();
    }

    public void handleNeg() {
        // (BUG: aplica sinal na expressão inteira quando já há operador no histórico)
        if (!stack.isEmpty()) {
            // comportamento "bugado": concatena tudo e põe um "-"
            StringBuilder sb = new StringBuilder();
            for (Object o : stack) {
                sb.append(o).append(' ');
            }
            sb.append(current);
            current = "-" + sb.toString().trim();
        } else {
            if (current.startsWith("-")) current = current.substring(1);
            else current = "-" + current;
        }
        updateDisplay();
    }

    public void handlePercent() {
        // (BUG: divide por 100 sem considerar contexto do operador anterior)
        try {
            current = String.valueOf(Double.parseDouble(current) / 100.0);
        } catch (NumberFormatException e) {
            current = "0";
        }
        updateDisplay();
    }
}

