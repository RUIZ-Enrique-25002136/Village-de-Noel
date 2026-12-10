package Village.Sorting;

import java.util.Comparator;
import java.util.List;

public interface SortingStrategy {
    default <T> void sort(List<T> list, Comparator<? super T> comparator) {
    }
}