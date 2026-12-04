import java.util.Random;


public class UniqueRandomGenerator {
    private final int n;
    private final Random random;

    public UniqueRandomGenerator(int n) {
        this(n, new Random());
    }

    // Fixed seeds make operation-count experiments repeatable.
    public UniqueRandomGenerator(int n, long seed) {
        this(n, new Random(seed));
    }

    private UniqueRandomGenerator(int n, Random random) {
        if (n < 1 || n > Integer.MAX_VALUE / 4) {
            throw new IllegalArgumentException("n must be between 1 and "
                    + (Integer.MAX_VALUE / 4));
        }
        this.n = n;
        this.random = random;
    }

    public int[] generate() {
        int[] numbers = new int[n];
        int count = 0;

        while (count < n) {
            int candidate = random.nextInt(4 * n) + 1;
            boolean duplicate = false;

            // Search only the portion of the array already filled.
            for (int i = 0; i < count; i++) {
                if (numbers[i] == candidate) {
                    duplicate = true;
                    break;
                }
            }

            if (!duplicate) {
                numbers[count] = candidate;
                count++;
            }
        }
        return numbers;
    }

    public static void main(String[] args) {
        // Use an argument to change the list size; default is 25.
        int n = (args.length > 0) ? Integer.parseInt(args[0]) : 25;
        UniqueRandomGenerator generator = new UniqueRandomGenerator(n);
        int[] numbers = generator.generate();

        System.out.println("n = " + n + "; allowed values: 1 through " + (4 * n));
        System.out.println("Generated unique integers:");
        for (int i = 0; i < numbers.length; i++) {
            System.out.printf("%4d ", numbers[i]);
            if ((i + 1) % 5 == 0 || i == numbers.length - 1) {
                System.out.println();
            }
        }
    }
}
