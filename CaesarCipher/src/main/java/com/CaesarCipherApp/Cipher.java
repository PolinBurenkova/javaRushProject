package com.CaesarCipherApp;

public class Cipher {
    private final char[] alphabet;

    public Cipher(char[] alphabet) {
        this.alphabet = alphabet;
    }

    public char[] getAlphabet() {
        return alphabet;
    }

    public String encrypt(String text, int shift) {
        return transform(text, shift, true);
    }

    public String decrypt(String text, int shift) {
        return transform(text, shift, false);
    }

    private String transform(String text, int shift, boolean encrypt) {
        StringBuilder result = new StringBuilder();
        int effectiveShift = encrypt ? shift : -shift;
        effectiveShift = ((effectiveShift % alphabet.length) + alphabet.length) % alphabet.length;

        for (char c : text.toLowerCase().toCharArray()) {
            int index = findCharIndex(c);
            if (index == -1) {
                result.append(c);
            } else {
                int newIndex = (index + effectiveShift + alphabet.length) % alphabet.length;
                result.append(alphabet[newIndex]);
            }
        }
        return result.toString();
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