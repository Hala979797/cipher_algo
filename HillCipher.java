public class HillCipher implements CipherAlgorithm {

    @Override
    public String encrypt(String plaintext, String key) {
        try {
            int[][] k = parseMatrix(key);
            String cleanText = plaintext.replaceAll("[^a-zA-Z]", "").toUpperCase();
            if (cleanText.length() % 2 != 0) cleanText += "X"; // إكمال الطول الزوجي

            StringBuilder result = new StringBuilder();
            for (int i = 0; i < cleanText.length(); i += 2) {
                int p1 = cleanText.charAt(i) - 'A';
                int p2 = cleanText.charAt(i + 1) - 'A';

                int c1 = ((k[0][0] * p1 + k[0][1] * p2) % 26 + 26) % 26;
                int c2 = ((k[1][0] * p1 + k[1][1] * p2) % 26 + 26) % 26;

                result.append((char) (c1 + 'A')).append((char) (c2 + 'A'));
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: مفتاح Hill يجب أن يكون 4 أرقام مفصولة بفاصلة (مثال: 3,3,2,5)";
        }
    }

    @Override
    public String decrypt(String ciphertext, String key) {
        try {
            int[][] k = parseMatrix(key);
            int det = ((k[0][0] * k[1][1] - k[0][1] * k[1][0]) % 26 + 26) % 26;
            int detInv = modInverse(det, 26);

            if (detInv == -1) {
                return "خطأ: محدد المصفوفة (" + det + ") ليس له معكوس مع 26، لا يمكن فك التشفير.";
            }

            // حساب معكوس المصفوفة mod 26
            int[][] invK = new int[2][2];
            invK[0][0] = (k[1][1] * detInv) % 26;
            invK[0][1] = (((-k[0][1] * detInv) % 26) + 26) % 26;
            invK[1][0] = (((-k[1][0] * detInv) % 26) + 26) % 26;
            invK[1][1] = (k[0][0] * detInv) % 26;

            String cleanText = ciphertext.replaceAll("[^a-zA-Z]", "").toUpperCase();
            if (cleanText.length() % 2 != 0) return "خطأ: النص المشفر لخوارزمية Hill يجب أن يكون طوله زوجياً.";

            StringBuilder result = new StringBuilder();
            for (int i = 0; i < cleanText.length(); i += 2) {
                int c1 = cleanText.charAt(i) - 'A';
                int c2 = cleanText.charAt(i + 1) - 'A';

                int p1 = ((invK[0][0] * c1 + invK[0][1] * c2) % 26 + 26) % 26;
                int p2 = ((invK[1][0] * c1 + invK[1][1] * c2) % 26 + 26) % 26;

                result.append((char) (p1 + 'A')).append((char) (p2 + 'A'));
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: مفتاح Hill يجب أن يكون 4 أرقام مفصولة بفاصلة (مثال: 3,3,2,5)";
        }
    }

    protected int[][] parseMatrix(String key) {
        String[] parts = key.split(",");
        if (parts.length != 4) throw new IllegalArgumentException();
        return new int[][]{
            {Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())},
            {Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim())}
        };
    }
}