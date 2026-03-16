public class TaskDistributor {

    public static int minDifference(int[] tasks) {
        if (tasks == null || tasks.length == 0) {
            return 0;
        }

        if (tasks.length == 1) {
            return tasks[0];
        }

        int totalSum = 0;
        for (int task : tasks) {
            totalSum += task;
        }

        int target = totalSum / 2;
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;

        for (int task : tasks) {
            for (int j = target; j >= task; j--) {
                if (dp[j - task]) {
                    dp[j] = true;
                }
            }
        }

        int sum1 = 0;
        for (int i = target; i >= 0; i--) {
            if (dp[i]) {
                sum1 = i;
                break;
            }
        }

        int sum2 = totalSum - sum1;

        return Math.abs(sum1 - sum2);
    }
}

