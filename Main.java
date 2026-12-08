import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        // عرض صفحة HTML
        server.createContext("/", exchange -> {
            byte[] response = Files.readAllBytes(Paths.get("index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });

        // عرض ملف CSS
        server.createContext("/style.css", exchange -> {
            byte[] response = Files.readAllBytes(Paths.get("style.css"));
            exchange.getResponseHeaders().set("Content-Type", "text/css; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });

        // معالجة التشفير وفك التشفير والـ ASCII
        server.createContext("/cipher", exchange -> {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            String algo = params.getOrDefault("algo", "caesar");
            String mode = params.getOrDefault("mode", "encrypt");
            String text = params.getOrDefault("text", "");
            String key  = params.getOrDefault("key", "");

            CipherAlgorithm cipher;
            switch (algo) {
                case "affine":      cipher = new AffineCipher(); break;
                case "vigenere":    cipher = new VigenereCipher(); break;
                case "hill":        cipher = new HillCipher(); break;
                case "hill_affine": cipher = new HillAffineCipher(); break;
                default:            cipher = new CaesarCipher(); break;
            }

            String result;
            if (mode.equals("encrypt")) {
                result = cipher.encrypt(text, key);
            } else if (mode.equals("decrypt")) {
                result = cipher.decrypt(text, key);
            } else {
                result = cipher.encodeToAscii(text);
            }

            byte[] responseBytes = result.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });

        server.start();
        System.out.println("المشروع يعمل بنجاح! افتح المتصفح على: http://localhost:8000");
    }

    // دالة لفك تشفير الروابط واستخراج القيم بشكل صحيح حتى مع المسافات والرموز
    private static Map<String, String> parseQuery(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null || query.isEmpty()) return result;
        for (String param : query.split("&")) {
            String[] entry = param.split("=", 2);
            String key = URLDecoder.decode(entry[0], StandardCharsets.UTF_8);
            String value = entry.length > 1 ? URLDecoder.decode(entry[1], StandardCharsets.UTF_8) : "";
            result.put(key, value);
        }
        return result;
    }
}