package com.CaesarCipherApp;

public class Validator {
    public boolean isValidKey(int key, char[] alphabet) {
        return key >= 0 && key < alphabet.length;
    }

    public boolean isValidText(String text) {
        return text != null && !text.isEmpty();
    }

    public boolean isValidFilePath(String filePath) {
        return filePath != null && !filePath.isEmpty();
    }
}