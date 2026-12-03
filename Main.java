import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.Queue;

public class Main {
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    // 1. Максимальная площадь острова
    public static int maxAreaOfIsland(int[][] grid) {
        if (grid.length == 0 || grid[0].length == 0) {
            return 0;
        }

        int rows = grid.length;
        int cols = grid[0].length;
        boolean[][] visited = new boolean[rows][cols];
        Queue<int[]> queue = new ArrayDeque<>();
        int maxArea = 0;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grid[row][col] == 0 || visited[row][col]) {
                    continue;
                }

                int area = 0;
                visited[row][col] = true;
                queue.add(new int[]{row, col});

                while (!queue.isEmpty()) {
                    int[] cell = queue.remove();
                    area++;

                    for (int[] direction : DIRECTIONS) {
                        int nextRow = cell[0] + direction[0];
                        int nextCol = cell[1] + direction[1];

                        if (inBounds(nextRow, nextCol, rows, cols)
                                && grid[nextRow][nextCol] == 1
                                && !visited[nextRow][nextCol]) {
                            visited[nextRow][nextCol] = true;
                            queue.add(new int[]{nextRow, nextCol});
                        }
                    }
                }

                maxArea = Math.max(maxArea, area);
            }
        }

        return maxArea;
    }

    // 2. Испорченные апельсины
    public static int orangesRotting(int[][] grid) {
        if (grid.length == 0 || grid[0].length == 0) {
            return 0;
        }

        int rows = grid.length;
        int cols = grid[0].length;
        boolean[][] rotted = new boolean[rows][cols];
        Queue<int[]> queue = new ArrayDeque<>();
        int fresh = 0;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grid[row][col] == 2) {
                    queue.add(new int[]{row, col});
                } else if (grid[row][col] == 1) {
                    fresh++;
                }
            }
        }

        int minutes = 0;
        while (fresh > 0 && !queue.isEmpty()) {
            int currentLayerSize = queue.size();

            // За минуту портятся соседи апельсинов из текущего слоя.
            for (int i = 0; i < currentLayerSize; i++) {
                int[] cell = queue.remove();

                for (int[] direction : DIRECTIONS) {
                    int nextRow = cell[0] + direction[0];
                    int nextCol = cell[1] + direction[1];

                    if (inBounds(nextRow, nextCol, rows, cols)
                            && grid[nextRow][nextCol] == 1
                            && !rotted[nextRow][nextCol]) {
                        rotted[nextRow][nextCol] = true;
                        fresh--;
                        queue.add(new int[]{nextRow, nextCol});
                    }
                }
            }

            minutes++;
        }

        return fresh == 0 ? minutes : -1;
    }

    private static boolean inBounds(int row, int col, int rows, int cols) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    // 3. Количество способов подняться по лестнице
    public static BigInteger climbStairs(int n) {
        BigInteger previous = BigInteger.ONE; // Один способ остаться на нулевой ступени.
        BigInteger current = BigInteger.ONE;

        for (int step = 1; step < n; step++) {
            BigInteger next = previous.add(current);
            previous = current;
            current = next;
        }

        return current;
    }

    // 4. Количество палиндромных подстрок
    public static long countSubstrings(String s) {
        int[] symbols = s.codePoints().toArray();
        long count = 0;

        for (int center = 0; center < symbols.length; center++) {
            count += countFromCenter(symbols, center, center);
            count += countFromCenter(symbols, center, center + 1);
        }

        return count;
    }

    private static int countFromCenter(int[] symbols, int left, int right) {
        int count = 0;

        while (left >= 0 && right < symbols.length && symbols[left] == symbols[right]) {
            count++;
            left--;
            right++;
        }

        return count;
    }

    // 5. Максимальное количество монет за шарики
    public static BigInteger maxCoins(int[] nums) {
        int size = nums.length + 2;
        BigInteger[] values = new BigInteger[size];
        values[0] = BigInteger.ONE;
        values[size - 1] = BigInteger.ONE;

        for (int i = 0; i < nums.length; i++) {
            values[i + 1] = BigInteger.valueOf(nums[i]);
        }

        // dp[left][right] хранит максимум для шариков строго между границами.
        BigInteger[][] dp = new BigInteger[size][size];
        for (int left = 0; left + 1 < size; left++) {
            dp[left][left + 1] = BigInteger.ZERO;
        }

        for (int width = 2; width < size; width++) {
            for (int left = 0; left + width < size; left++) {
                int right = left + width;
                BigInteger boundaryProduct = values[left].multiply(values[right]);
                BigInteger best = null;

                // Если last лопается последним, его соседи — left и right.
                for (int last = left + 1; last < right; last++) {
                    BigInteger coins = dp[left][last].add(dp[last][right])
                            .add(boundaryProduct.multiply(values[last]));
                    if (best == null || coins.compareTo(best) > 0) {
                        best = coins;
                    }
                }

                dp[left][right] = best;
            }
        }

        return dp[0][size - 1];
    }

    public static void main(String[] args) {
        int[][] islands = {{1, 1, 0}, {1, 0, 1}, {0, 0, 1}};
        int[][] oranges = {{2, 1, 1}, {1, 1, 0}, {0, 1, 1}};

        System.out.println("Максимальная площадь острова — " + maxAreaOfIsland(islands));
        System.out.println("Минут до порчи всех апельсинов — " + orangesRotting(oranges));
        System.out.println("Способов подняться на 5 ступеней — " + climbStairs(5));
        System.out.println("Палиндромных подстрок в aaa — " + countSubstrings("aaa"));
        System.out.println("Максимум монет для [3, 1, 5, 8] — "
                + maxCoins(new int[]{3, 1, 5, 8}));
    }
}
