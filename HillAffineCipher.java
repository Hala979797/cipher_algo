public class HillAffineCipher extends HillCipher {

    @Override
    public String encrypt(String plaintext, String key) {
        try {
            String[] parts = key.split(",");
            if (parts.length != 6) throw new IllegalArgumentException();

            int[][] k = {
                {Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())},
                {Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim())}
            };
            int b1 = Integer.parseInt(parts[4].trim());
            int b2 = Integer.parseInt(parts[5].trim());

            String cleanText = plaintext.replaceAll("[^a-zA-Z]", "").toUpperCase();
            if (cleanText.length() % 2 != 0) cleanText += "X";

            StringBuilder result = new StringBuilder();
            for (int i = 0; i < cleanText.length(); i += 2) {
                int p1 = cleanText.charAt(i) - 'A';
                int p2 = cleanText.charAt(i + 1) - 'A';

                int c1 = (((k[0][0] * p1 + k[0][1] * p2 + b1) % 26) + 26) % 26;
                int c2 = (((k[1][0] * p1 + k[1][1] * p2 + b2) % 26) + 26) % 26;

                result.append((char) (c1 + 'A')).append((char) (c2 + 'A'));
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: مفتاح Hill-Affine يتطلب 6 أرقام: 4 للمصفوفة و2 للإزاحة (مثال: 3,3,2,5,4,7)";
        }
    }

    @Override
    public String decrypt(String ciphertext, String key) {
        try {
            String[] parts = key.split(",");
            if (parts.length != 6) throw new IllegalArgumentException();

            int[][] k = {
                {Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())},
                {Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim())}
            };
            int b1 = Integer.parseInt(parts[4].trim());
            int b2 = Integer.parseInt(parts[5].trim());

            int det = ((k[0][0] * k[1][1] - k[0][1] * k[1][0]) % 26 + 26) % 26;
            int detInv = modInverse(det, 26);

            if (detInv == -1) {
                return "خطأ: محدد المصفوفة (" + det + ") ليس له معكوس مع 26.";
            }

            int[][] invK = new int[2][2];
            invK[0][0] = (k[1][1] * detInv) % 26;
            invK[0][1] = (((-k[0][1] * detInv) % 26) + 26) % 26;
            invK[1][0] = (((-k[1][0] * detInv) % 26) + 26) % 26;
            invK[1][1] = (k[0][0] * detInv) % 26;

            String cleanText = ciphertext.replaceAll("[^a-zA-Z]", "").toUpperCase();
            if (cleanText.length() % 2 != 0) return "خطأ: النص المشفر يجب أن يكون طوله زوجياً.";

            StringBuilder result = new StringBuilder();
            for (int i = 0; i < cleanText.length(); i += 2) {
                // طرح متجه الإزاحة أولاً: (C - B)
                int y1 = (((cleanText.charAt(i) - 'A' - b1) % 26) + 26) % 26;
                int y2 = (((cleanText.charAt(i + 1) - 'A' - b2) % 26) + 26) % 26;

                // الضرب في معكوس المصفوفة: K^-1 * (C - B)
                int p1 = (((invK[0][0] * y1 + invK[0][1] * y2) % 26) + 26) % 26;
                int p2 = (((invK[1][0] * y1 + invK[1][1] * y2) % 26) + 26) % 26;

                result.append((char) (p1 + 'A')).append((char) (p2 + 'A'));
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: مفتاح Hill-Affine يتطلب 6 أرقام (مثال: 3,3,2,5,4,7)";
        }
    }
}