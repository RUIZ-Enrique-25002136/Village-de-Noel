package Village;

import java.util.Comparator;
import java.util.List;

/**
 * Stratégie générique de tri d'une liste d'éléments (pattern Strategy).
 *
 * @param <T> le type des éléments à trier
 */
public interface SortingStrategy<T> {
    /**
     * Trie la liste fournie selon le comparateur donné.
     *
     * @param items      la liste d'éléments à trier
     * @param comparator le comparateur définissant l'ordre des éléments
     */
    void sort(List<T> items, Comparator<T> comparator);
}
