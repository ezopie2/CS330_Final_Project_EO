import java.util.Locale;

/** Compare sorting algorithms on identical seeded inputs. */
public class SortingBenchmark {
    // A second algorithm implements this interface; the harness stays unchanged.
    public interface SortAlgorithm {
        String name();
        long sort(int[] values);
    }

    public static class InsertionSort implements SortAlgorithm {
        public String name() { return "Insertion sort"; }

        // Basic operation: one executed comparison of an array value with key.
        // Index checks, assignments, and loop increments are not counted.
        public long sort(int[] values) {
            long comparisons = 0;
            for (int i = 1; i < values.length; i++) {
                int key = values[i];
                int j = i - 1;
                while (j >= 0) {
                    comparisons++;
                    if (values[j] > key) {
                        values[j + 1] = values[j];
                        j--;
                    } else {
                        break;
                    }
                }
                values[j + 1] = key;
            }
            return comparisons;
        }
    }

    private enum InputOrder { RANDOM, SORTED, REVERSE }

    private static class Statistics {
        long count, totalComparisons, minComparisons = Long.MAX_VALUE;
        long maxComparisons = Long.MIN_VALUE, totalNanos;
        long minNanos = Long.MAX_VALUE, maxNanos = Long.MIN_VALUE;

        void add(long comparisons, long nanos) {
            count++;
            totalComparisons += comparisons;
            minComparisons = Math.min(minComparisons, comparisons);
            maxComparisons = Math.max(maxComparisons, comparisons);
            totalNanos += nanos;
            minNanos = Math.min(minNanos, nanos);
            maxNanos = Math.max(maxNanos, nanos);
        }

        void print(String algorithm, int n, InputOrder order) {
            System.out.printf(Locale.US,
                "%s,%d,%s,%d,%d,%d,%.3f,%d,%d,%.6f,%.6f,%.6f%n",
                algorithm, n, order, count, totalComparisons, totalNanos,
                (double) totalComparisons / count, minComparisons,
                maxComparisons, totalNanos / (count * 1_000_000.0),
                minNanos / 1_000_000.0, maxNanos / 1_000_000.0);
        }
    }

    private static void verify(int[] before, int[] after) {
        if (before.length != after.length) throw new AssertionError("Length changed");
        // Sortedness plus exact membership checks: no library sort is used.
        for (int i = 1; i < after.length; i++) {
            if (after[i - 1] > after[i]) throw new AssertionError("Unsorted result");
        }
        for (int value : before) {
            int low = 0, high = after.length - 1;
            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (after[mid] == value) break;
                if (after[mid] < value) low = mid + 1;
                else high = mid - 1;
            }
            if (low > high) throw new AssertionError("Value lost");
        }
        // Benchmark inputs are unique; membership and equal lengths therefore
        // prove preservation of all input elements.
    }

    private static int[] arrange(int[] source, InputOrder order) {
        int[] result = source.clone();
        if (order != InputOrder.RANDOM) {
            // Untimed preparation, independent of the algorithm being measured.
            new InsertionSort().sort(result);
            if (order == InputOrder.REVERSE) {
                for (int i = 0; i < result.length / 2; i++) {
                    int other = result.length - 1 - i;
                    int temp = result[i];
                    result[i] = result[other];
                    result[other] = temp;
                }
            }
        }
        return result;
    }

    public static void benchmark(SortAlgorithm algorithm, int[] sizes,
                                 int trials, int warmups, long seed) {
        if (trials < 1 || warmups < 0) throw new IllegalArgumentException();
        System.out.println("# algorithm=" + algorithm.name());
        System.out.println("# timing=wall-clock elapsed via System.nanoTime; sort only");
        System.out.println("# trials=" + trials + ", warmups_per_size_and_order="
                           + warmups + ", base_seed=" + seed);
        System.out.println("# java=" + System.getProperty("java.version")
                           + ", vm=" + System.getProperty("java.vm.name"));
        System.out.println("# os=" + System.getProperty("os.name") + ", arch="
                           + System.getProperty("os.arch") + ", processors="
                           + Runtime.getRuntime().availableProcessors());
        System.out.println("algorithm,n,input,trials,total_comparisons,total_ns,"
            + "mean_comparisons,min_comparisons,max_comparisons,mean_ms,min_ms,max_ms");
        for (int n : sizes) {
            Statistics[] stats = new Statistics[InputOrder.values().length];
            for (int i = 0; i < stats.length; i++) stats[i] = new Statistics();
            // Same random lists and seeds can be reused by a second algorithm.
            for (int trial = -warmups; trial < trials; trial++) {
                long trialSeed = seed + 1_000_003L * n + trial;
                int[] source = new UniqueRandomGenerator(n, trialSeed).generate();
                for (InputOrder order : InputOrder.values()) {
                    int[] before = arrange(source, order);
                    int[] values = before.clone();
                    long start = System.nanoTime();
                    long comparisons = algorithm.sort(values);
                    long elapsed = System.nanoTime() - start;
                    verify(before, values); // outside the timed region
                    if (trial >= 0) stats[order.ordinal()].add(comparisons, elapsed);
                }
            }
            for (InputOrder order : InputOrder.values()) {
                stats[order.ordinal()].print(algorithm.name(), n, order);
            }
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        int trials = args.length > 0 ? Integer.parseInt(args[0]) : 30;
        int warmups = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        long seed = args.length > 2 ? Long.parseLong(args[2]) : 3302026L;
        int[] sizes = {250, 500, 1000, 2000, 4000};
        benchmark(new InsertionSort(), sizes, trials, warmups, seed);
        benchmark(new MergeSort(), sizes, trials, warmups, seed);
    }
}
