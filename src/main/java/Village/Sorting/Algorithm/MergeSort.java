package Village.Sorting.Algorithm;


import Village.Sorting.SortingStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MergeSort implements SortingStrategy {

    public <T> void sort(List<T> list, Comparator<? super T> comparator) {
        if (list == null || comparator == null || list.size() < 2) return;
        List<T> sorted = mergeSort(new ArrayList<>(list), comparator);
        for (int i = 0; i < sorted.size(); i++) {
            list.set(i, sorted.get(i));
        }
    }

    private <T> List<T> mergeSort(List<T> items, Comparator<? super T> cmp) {
        if (items.size() < 2) return items;

        int mid = items.size() / 2;
        List<T> left = mergeSort(new ArrayList<>(items.subList(0, mid)), cmp);
        List<T> right = mergeSort(new ArrayList<>(items.subList(mid, items.size())), cmp);
        return merge(left, right, cmp);
    }

    private <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> cmp) {
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            // <= 0 : en cas d'égalité on garde l'élément de gauche (tri stable)
            if (cmp.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }
}