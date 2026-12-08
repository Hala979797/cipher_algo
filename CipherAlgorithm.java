public interface CipherAlgorithm {
    String encrypt(String plaintext, String key);
    String decrypt(String ciphertext, String key);

    // تحويل النص إلى رموز ASCII
    default String encodeToAscii(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            sb.append((int) c).append(" ");
        }
        return sb.toString().trim();
    }

    // دالة مساعدة لإيجاد المعكوس الضربي (Modular Inverse) في باقي القسمة على 26
    default int modInverse(int a, int m) {
        a = ((a % m) + m) % m;
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) return x;
        }
        return -1; // لا يوجد معكوس
    }
}