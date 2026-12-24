package com.caesarcipher;

public class StatisticalAnalyzer {
    private final char[] alphabet;
    private final Cipher cipher;

    public StatisticalAnalyzer(char[] alphabet) {
        this.alphabet = alphabet;
        this.cipher = new Cipher(alphabet);
    }

    public String decryptByStatisticalAnalysis(String encryptedText) {
        double[] encryptedStats = calculateStatistics(encryptedText);
        double[] russianStats = getRussianLanguageStatistics();

        int bestShift = 0;
        double bestScore = Double.MAX_VALUE;

        for (int shift = 0; shift < alphabet.length; shift++) {
            double score = 0;
            for (int i = 0; i < alphabet.length; i++) {
                int shiftedIndex = (i + shift) % alphabet.length;
                double diff = encryptedStats[i] - russianStats[shiftedIndex];
                score += diff * diff;
            }

            if (score < bestScore) {
                bestScore = score;
                bestShift = shift;
            }
        }

        String decrypted = cipher.decrypt(encryptedText, bestShift);
        return "Найденный ключ (стат. анализ): " + bestShift + "\n\n" + decrypted;
    }

    private double[] calculateStatistics(String text) {
        double[] stats = new double[alphabet.length];
        int totalChars = 0;

        for (char c : text.toLowerCase().toCharArray()) {
            int index = findCharIndex(c);
            if (index != -1) {
                stats[index]++;
                totalChars++;
            }
        }

        if (totalChars > 0) {
            for (int i = 0; i < stats.length; i++) {
                stats[i] = stats[i] / totalChars * 1000;
            }
        }

        return stats;
    }

    private double[] getRussianLanguageStatistics() {
        return new double[]{
                62, 14, 38, 17, 74, 72, 7, 16,
                65, 12, 35, 35, 32, 67, 109, 40,
                47, 55, 63, 26, 6, 9, 28, 7,
                4, 18, 7, 18, 25, 5,
                12, 6, 1, 1, 8, 3, 3, 1, 2, 145
        };
    }

    private int findCharIndex(char c) {
        for (int i = 0; i < alphabet.length; i++) {
            if (alphabet[i] == c) {
                return i;
            }
        }
        return -1;
    }
}
