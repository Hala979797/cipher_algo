public class CaesarCipher implements CipherAlgorithm {

    @Override
    public String encrypt(String plaintext, String key) {
        try {
            int shift = Integer.parseInt(key.trim()) % 26;
            StringBuilder result = new StringBuilder();
            for (char c : plaintext.toUpperCase().toCharArray()) {
                if (Character.isLetter(c)) {
                    char enc = (char) (((c - 'A' + shift + 26) % 26) + 'A');
                    result.append(enc);
                } else {
                    result.append(c);
                }
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: يجب أن يكون مفتاح Caesar رقماً صحيحاً (مثال: 3)";
        }
    }

    @Override
    public String decrypt(String ciphertext, String key) {
        try {
            int shift = Integer.parseInt(key.trim()) % 26;
            return encrypt(ciphertext, String.valueOf(-shift));
        } catch (Exception e) {
            return "خطأ: يجب أن يكون مفتاح Caesar رقماً صحيحاً (مثال: 3)";
        }
    }
}