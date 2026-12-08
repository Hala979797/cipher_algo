public class VigenereCipher implements CipherAlgorithm {

    @Override
    public String encrypt(String plaintext, String key) {
        String cleanKey = key.replaceAll("[^a-zA-Z]", "").toUpperCase();
        if (cleanKey.isEmpty()) return "خطأ: مفتاح Vigenere يجب أن يحتوي على حروف إنجليزية.";

        StringBuilder result = new StringBuilder();
        int keyIndex = 0;

        for (char c : plaintext.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = cleanKey.charAt(keyIndex % cleanKey.length()) - 'A';
                char enc = (char) (((c - 'A' + shift) % 26) + 'A');
                result.append(enc);
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    @Override
    public String decrypt(String ciphertext, String key) {
        String cleanKey = key.replaceAll("[^a-zA-Z]", "").toUpperCase();
        if (cleanKey.isEmpty()) return "خطأ: مفتاح Vigenere يجب أن يحتوي على حروف إنجليزية.";

        StringBuilder result = new StringBuilder();
        int keyIndex = 0;

        for (char c : ciphertext.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = cleanKey.charAt(keyIndex % cleanKey.length()) - 'A';
                char dec = (char) (((c - 'A' - shift + 26) % 26) + 'A');
                result.append(dec);
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}