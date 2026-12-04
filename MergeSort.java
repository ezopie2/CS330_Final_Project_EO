/** Top-down mergesort with one auxiliary array and a count of key comparisons. */
public class MergeSort implements SortingBenchmark.SortAlgorithm {
    @Override
    public String name() {
        return "Mergesort";
    }

    @Override
    public long sort(int[] values) {
        return sortRange(values, new int[values.length], 0, values.length);
    }

    // Sort the half-open range [start, end).
    private long sortRange(int[] values, int[] buffer, int start, int end) {
        if (end - start < 2) return 0;
        int middle = start + (end - start) / 2;
        long comparisons = sortRange(values, buffer, start, middle);
        comparisons += sortRange(values, buffer, middle, end);

        int left = start;
        int right = middle;
        int out = start;
        while (left < middle && right < end) {
            comparisons++;
            if (values[left] <= values[right]) {
                buffer[out++] = values[left++];
            } else {
                buffer[out++] = values[right++];
            }
        }
        while (left < middle) buffer[out++] = values[left++];
        while (right < end) buffer[out++] = values[right++];
        System.arraycopy(buffer, start, values, start, end - start);
        return comparisons;
    }
}
