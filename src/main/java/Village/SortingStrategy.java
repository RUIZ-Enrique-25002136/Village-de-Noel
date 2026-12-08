package Village;

import java.util.Comparator;
import java.util.List;

public interface SortingStrategy<T> {
    void sort(List<T> items, Comparator<T> comparator);
}
