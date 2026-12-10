package Village.Sorting.Algorithm;

import Village.Sorting.SortingStrategy;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class QuickSort implements SortingStrategy {
    private final Random random = new Random();


    public <T> void sort(List<T> list, Comparator<? super T> comparator) {
        if (list == null || comparator == null || list.size() < 2) return;
        quickSort(list, 0, list.size() - 1, comparator);
    }

    private <T> void quickSort(List<T> list, int low, int high, Comparator<? super T> cmp) {
        // On récurse sur la plus petite partie et on boucle sur l'autre :
        // la profondeur de pile reste en O(log n)
        while (low < high) {
            int p = partition(list, low, high, cmp);
            if (p - low < high - p) {
                quickSort(list, low, p - 1, cmp);
                low = p + 1;
            } else {
                quickSort(list, p + 1, high, cmp);
                high = p - 1;
            }
        }
    }

    private <T> int partition(List<T> list, int low, int high, Comparator<? super T> cmp) {
        // Pivot aléatoire, placé en fin de plage
        Collections.swap(list, low + random.nextInt(high - low + 1), high);
        T pivot = list.get(high);

        int i = low;
        for (int j = low; j < high; j++) {
            if (cmp.compare(list.get(j), pivot) < 0) {
                Collections.swap(list, i++, j);
            }
        }
        Collections.swap(list, i, high);
        return i;
    }
}