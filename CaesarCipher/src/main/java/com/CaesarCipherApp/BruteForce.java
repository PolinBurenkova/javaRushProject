package com.CaesarCipherApp;


public class BruteForce {
    private final char[] alphabet;
    private final Cipher cipher;

    public BruteForce(char[] alphabet) {
        this.alphabet = alphabet;
        this.cipher = new Cipher(alphabet);
    }

    public String decryptByBruteForce(String encryptedText) {
        String bestResult = "";
        int bestScore = -1;

        for (int key = 0; key < alphabet.length; key++) {
            String decrypted = cipher.decrypt(encryptedText, key);
            int score = calculateScore(decrypted);

            if (score > bestScore) {
                bestScore = score;
                bestResult = decrypted;
            }
        }

        return "Найденный ключ: " + bestScore + "\n\n" + bestResult;
    }

    private int calculateScore(String text) {
        int score = 0;
        String commonWords = " и в на что с по а это он она они мы вы";
        String[] words = text.split(" ");

        for (String word : words) {
            if (commonWords.contains(" " + word + " ")) {
                score++;
            }
        }

        // Бонус за пробелы (хорошие тексты имеют ~15-20% пробелов)
        int spaceCount = 0;
        for (char c : text.toCharArray()) {
            if (c == ' ') spaceCount++;
        }
        if (text.length() > 0) {
            double spaceRatio = (double) spaceCount / text.length();
            if (spaceRatio > 0.1 && spaceRatio < 0.25) {
                score += 5;
            }
        }

        return score;
    }
}