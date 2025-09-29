import java.util.Arrays;

class Solution {
    public long countSubarrays(int[] nums, int k) {
        int max = Integer.MIN_VALUE;
        for (int num: nums) max = Math.max(max, num);
        int n = nums.length;

        int maxCount = 0;
        int l = 0;
        long ans = 0;
        for (int x = 0; x < n; x++) {
            if (nums[x] == max) maxCount++;

            while (maxCount == k) {
                if (nums[l] == max) maxCount--;
                ans += n - x;
                l++;
            }

        }
        return ans;
    }
}