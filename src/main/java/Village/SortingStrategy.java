package Village;

import java.util.Comparator;
import java.util.List;

public interface SortingStrategy {
    static <T> void sort(List<T> list, Comparator<? super T> comparator) {
    }
}