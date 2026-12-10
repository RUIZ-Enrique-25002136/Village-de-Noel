package Village.Sorting;

import java.util.Comparator;
import java.util.List;

/**
 * Contrat de stratégie de tri générique (pattern Strategy) utilisé par {@link Village.SantaVillage}
 * pour trier dynamiquement les listes de personnages et de bâtiments.
 */
public interface SortingStrategy {

    /**
     * Trie sur place la liste fournie selon le comparateur spécifié.
     *
     * @param <T>        type des éléments contenus dans la liste
     * @param list       liste à trier sur place
     * @param comparator comparateur définissant l'ordre des éléments
     */
    <T> void sort(List<T> list, Comparator<? super T> comparator);
}
