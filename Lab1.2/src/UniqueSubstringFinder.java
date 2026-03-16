public class UniqueSubstringFinder {

    public static String longestUniqueSubstring(String s) {
        if (s == null || s.length() == 0) {
            return "";
        }

        if (s.length() == 1) {
            return s;
        }

        int[] lastSeenIndex = new int[26];
        for (int i = 0; i < 26; i++) {
            lastSeenIndex[i] = -1;
        }

        int maxLength = 0;
        int maxStart = 0;
        int windowStart = 0;

        for (int windowEnd = 0; windowEnd < s.length(); windowEnd++) {
            char currentChar = s.charAt(windowEnd);
            int charIndex = currentChar - 'a';

            if (lastSeenIndex[charIndex] >= windowStart) {
                windowStart = lastSeenIndex[charIndex] + 1;
            }

            lastSeenIndex[charIndex] = windowEnd;

            int currentLength = windowEnd - windowStart + 1;

            if (currentLength > maxLength) {
                maxLength = currentLength;
                maxStart = windowStart;
            }
        }

        return s.substring(maxStart, maxStart + maxLength);
    }
}
