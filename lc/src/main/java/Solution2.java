class Solution2 {
    public int longestPalindrome(String s, String t) {
        int lenS = s.length(), lenT = t.length();
        int ans = 0;
        for (int x = 0; x < lenS; x++) {
            for(int y = lenS - x; y >= 0; y--) {
                for (int z = 0; z < lenT; z++) {
                    for (int i = lenT - z; i >= 0; i--) {
                        String test = s.substring(x, x + y) + t.substring(z, z + i);
                        if (isPalindrome(test)){
                            ans = Math.max(test.length(), ans);
                        };
                    }
                }
            }
        }
        return ans;
    }

    private boolean isPalindrome(String s) {
        int len = s.length();
        for (int x = 0; x < len / 2; x++) {
            if (s.charAt(x) != s.charAt(len - 1 - x)) return false;
        }
        return true;
    }
}