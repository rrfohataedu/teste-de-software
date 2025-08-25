package org.example.blackbox;

import org.example.CalculatorBuggy;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de Caixa-Preta para a calculadora, baseados no plano resumido.
 * Não acessamos estado interno nem código-fonte: apenas a "tela" (getDisplayValue)
 * e os botões (handleNumber, handleOp, handleEq, etc.).
 */
public class CalculatorBlackBoxTest {

    CalculatorBuggy calc;

    @BeforeEach
    void setUp() { calc = new CalculatorBuggy(); }

    // ====== Essenciais (E1..E6) ======
    @Test @DisplayName("E1: 2 + 3 = 5")
    void e1_addition() {
        calc.handleNumber("2"); calc.handleOp("+"); calc.handleNumber("3"); calc.handleEq();
        assertEquals("5.0", calc.getDisplayValue());
    }

    @Test @DisplayName("E2: 9 - 4 = 5")
    void e2_sub() {
        calc.handleNumber("9"); calc.handleOp("-"); calc.handleNumber("4"); calc.handleEq();
        assertEquals("5.0", calc.getDisplayValue());
    }

    @Test @DisplayName("E3: 7 × 8 = 56")
    void e3_mul() {
        calc.handleNumber("7"); calc.handleOp("*"); calc.handleNumber("8"); calc.handleEq();
        assertEquals("56.0", calc.getDisplayValue());
    }

    @Test @DisplayName("E4: 8 ÷ 2 = 4")
    void e4_div() {
        calc.handleNumber("8"); calc.handleOp("/"); calc.handleNumber("2"); calc.handleEq();
        assertEquals("4.0", calc.getDisplayValue());
    }

    @Test @DisplayName("E5: 1.5 + 2 = 3.5")
    void e5_decimal() {
        calc.handleNumber("1"); calc.handleDot(); calc.handleNumber("5"); calc.handleOp("+"); calc.handleNumber("2"); calc.handleEq();
        assertEquals("3.5", calc.getDisplayValue());
    }

    @Test @DisplayName("E6: 123 CE 4 = 4")
    void e6_clearEntry() {
        calc.handleNumber("1"); calc.handleNumber("2"); calc.handleNumber("3");
        calc.handleClearEntry();
        calc.handleNumber("4"); calc.handleEq();
        assertEquals("4.0", calc.getDisplayValue(), "CE deve limpar apenas a entrada corrente");
    }

    // ====== Caça-bugs (B1..B9) ======
    @Test @DisplayName("B1: 2 + 3 × 4 -> deve respeitar precedência")
    void b1_precedence() {
        calc.handleNumber("2"); calc.handleOp("+"); calc.handleNumber("3"); calc.handleOp("*"); calc.handleNumber("4"); calc.handleEq();
        // Esperado matematicamente: 14.0; versão sequencial costuma dar 20.0
        assertEquals("14.0", calc.getDisplayValue());
    }

    @Test @DisplayName("B2: Duplo ponto decimal deve ser bloqueado")
    void b2_doubleDot() {
        calc.handleNumber("3"); calc.handleDot(); calc.handleDot(); calc.handleNumber("1"); // segundo ponto não deveria entrar
        calc.handleEq();
        assertFalse(calc.getDisplayValue().contains(".."), "Não deve aceitar 2º ponto decimal");
    }

    @Test @DisplayName("B3: Percentual contextual (200 + 10%) = 220")
    void b3_percentContext() {
        calc.handleNumber("2"); calc.handleNumber("0"); calc.handleNumber("0");
        calc.handleOp("+"); calc.handleNumber("1"); calc.handleNumber("0");
        calc.handlePercent(); // deveria calcular 10% de 200
        calc.handleEq();
        assertEquals("220.0", calc.getDisplayValue());
    }

    @Test @DisplayName("B4: ± deve trocar sinal do número atual, não da expressão inteira")
    void b4_neg() {
        calc.handleNumber("5"); calc.handleOp("+"); calc.handleNeg(); calc.handleNumber("3"); calc.handleEq();
        assertEquals("2.0", calc.getDisplayValue());
    }

    @Test @DisplayName("B5: Divisão por zero -> mensagem de erro")
    void b5_divZero() {
        calc.handleNumber("5"); calc.handleOp("/"); calc.handleNumber("0"); calc.handleEq();
        assertTrue(calc.getDisplayValue().toLowerCase().contains("erro"), "Deve apresentar mensagem de erro");
    }

    @Test @DisplayName("B6: Repetir '=' reaplica a última operação")
    void b6_repeatEq() {
        calc.handleNumber("2"); calc.handleOp("+"); calc.handleNumber("3"); calc.handleEq(); // 5
        calc.handleEq(); // deveria aplicar +3 novamente -> 8
        assertEquals("8.0", calc.getDisplayValue());
    }

    @Test @DisplayName("B7: Enter atua como '=' (simulado por handleEq)")
    void b7_enterAsEq() {
        calc.handleNumber("2"); calc.handleNumber("2"); calc.handleEq();
        assertEquals("22.0", calc.getDisplayValue()); // comportamento provável da calculadora atual (concatenação)
    }

    @Test @DisplayName("B8: Limpar (C) deve resetar todo estado")
    void b8_clearAllResets() {
        calc.handleNumber("9"); calc.handleOp("+"); calc.handleNumber("1"); calc.handleClearAll();
        calc.handleNumber("7"); calc.handleEq();
        assertEquals("7.0", calc.getDisplayValue());
    }

    @Test @DisplayName("B9: Precisão decimal aceitável (0.1 + 0.2 ≈ 0.3)")
    void b9_decimalPrecision() {
        calc.handleNumber("0"); calc.handleDot(); calc.handleNumber("1");
        calc.handleOp("+"); calc.handleNumber("0"); calc.handleDot(); calc.handleNumber("2"); calc.handleEq();
        assertEquals("0.3", calc.getDisplayValue());
    }
}
