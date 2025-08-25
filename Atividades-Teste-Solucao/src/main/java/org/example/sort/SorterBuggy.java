package org.example.sort;

import java.util.Arrays;

/**
 * Implementação propositalmente com bug para a atividade de Caixa-Branca.
 * O método selectionSort possui um erro lógico: o laço interno usa 'j < i' em vez de 'j < n',
 * o que deixa a última posição sem ser varrida corretamente em alguns cenários.
 */
public class SorterBuggy {

    public int[] selectionSort(int[] arr) {
        if (arr == null) return null;
        int n = arr.length;
        int[] a = Arrays.copyOf(arr, n);

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < i; j++) { // BUG: deveria ser j < n
                if (a[j] < a[minIdx]) {
                    minIdx = j;
                }
            }
            int tmp = a[i];
            a[i] = a[minIdx];
            a[minIdx] = tmp;
        }
        return a;
    }
}
