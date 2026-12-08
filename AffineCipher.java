public class AffineCipher implements CipherAlgorithm {

    @Override
    public String encrypt(String plaintext, String key) {
        try {
            String[] parts = key.split(",");
            int a = Integer.parseInt(parts[0].trim());
            int b = Integer.parseInt(parts[1].trim());

            if (modInverse(a, 26) == -1) {
                return "خطأ: قيمة a يجب أن تكون أولية نسبياً مع 26 (مثل: 1, 3, 5, 7, 9, 11, 15, 17, 19, 21, 23, 25)";
            }

            StringBuilder result = new StringBuilder();
            for (char c : plaintext.toUpperCase().toCharArray()) {
                if (Character.isLetter(c)) {
                    int x = c - 'A';
                    char enc = (char) ((((a * x + b) % 26 + 26) % 26) + 'A');
                    result.append(enc);
                } else {
                    result.append(c);
                }
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: صيغة مفتاح Affine هي a,b (مثال: 5,8)";
        }
    }

    @Override
    public String decrypt(String ciphertext, String key) {
        try {
            String[] parts = key.split(",");
            int a = Integer.parseInt(parts[0].trim());
            int b = Integer.parseInt(parts[1].trim());
            int aInv = modInverse(a, 26);

            if (aInv == -1) {
                return "خطأ: لا يوجد معكوس ضربي للرقم a مع 26، لا يمكن فك التشفير.";
            }

            StringBuilder result = new StringBuilder();
            for (char c : ciphertext.toUpperCase().toCharArray()) {
                if (Character.isLetter(c)) {
                    int y = c - 'A';
                    char dec = (char) ((((aInv * (y - b)) % 26 + 26) % 26) + 'A');
                    result.append(dec);
                } else {
                    result.append(c);
                }
            }
            return result.toString();
        } catch (Exception e) {
            return "خطأ: صيغة مفتاح Affine هي a,b (مثال: 5,8)";
        }
    }
}