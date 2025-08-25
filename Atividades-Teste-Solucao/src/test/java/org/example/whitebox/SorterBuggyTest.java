package org.example.whitebox;

import org.example.sort.SorterBuggy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de Caixa-Branca para expor o bug em SorterBuggy.selectionSort.
 * O laço interno incorreto faz com que alguns elementos não sejam considerados.
 */
public class SorterBuggyTest {

    @Test
    void shouldSortSmallArray() {
        SorterBuggy s = new SorterBuggy();
        int[] sorted = s.selectionSort(new int[]{3,2,1});
        // Este teste evidencia o bug (esperado [1,2,3]).
        assertArrayEquals(new int[]{1,2,3}, sorted);
    }

    @Test
    void shouldHandleDuplicates() {
        SorterBuggy s = new SorterBuggy();
        int[] sorted = s.selectionSort(new int[]{2,2,1,1});
        assertArrayEquals(new int[]{1,1,2,2}, sorted);
    }

    @Test
    void shouldReturnNullOnNull() {
        SorterBuggy s = new SorterBuggy();
        assertNull(s.selectionSort(null));
    }
}
