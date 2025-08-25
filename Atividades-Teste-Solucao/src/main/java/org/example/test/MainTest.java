package org.example.test;

import org.example.CalculatorBuggy;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class MainTest {
    public static void main(String[] args) {
        CalculatorBuggy calc = new CalculatorBuggy();

        // ===== Teste 1: 2 + 3 * 4 =====
        System.out.println("Teste 1: 2 + 3 * 4");
        calc.handleNumber("2");
        calc.handleOp("+");
        calc.handleNumber("3");
        calc.handleOp("*");
        calc.handleNumber("4");
        calc.handleEq(); // resultado esperado: 14 (mas BUG dá 20)

        System.out.println("Expressão: " + calc.getDisplayExpr());
        System.out.println("Resultado: " + calc.getDisplayValue());
        System.out.println();

        // ===== Teste 2: 10 / 2 =====
        System.out.println("Teste 2: 10 / 2");
        calc.handleClearAll();
        calc.handleNumber("1");
        calc.handleNumber("0");
        calc.handleOp("/");
        calc.handleNumber("2");
        calc.handleEq(); // esperado: 5

        System.out.println("Expressão: " + calc.getDisplayExpr());
        System.out.println("Resultado: " + calc.getDisplayValue());
        System.out.println();

        // ===== Teste 3: porcentagem 50% =====
        System.out.println("Teste 3: 50 %");
        calc.handleClearAll();
        calc.handleNumber("5");
        calc.handleNumber("0");
        calc.handlePercent(); // divide por 100
        System.out.println("Resultado: " + calc.getDisplayValue());
        System.out.println();

        // ===== Teste 4: negativo =====
        System.out.println("Teste 4: número negativo");
        calc.handleClearAll();
        calc.handleNumber("8");
        calc.handleNeg();
        System.out.println("Resultado: " + calc.getDisplayValue());
    }
}
