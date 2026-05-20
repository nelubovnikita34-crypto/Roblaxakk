import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    public static void main(String[] args) {
        String filePath = "C:\\Users\\Nikit\\Downloads\\order_72_goods.txt";

        // Два отдельных списка для разделения результатов
        List<RobloxAccount> aliveAccounts = new ArrayList<>();
        List<RobloxAccount> deadAccounts = new ArrayList<>();

        Pattern robuxPattern = Pattern.compile("robux=(\\d+)");
        Pattern summaryPattern = Pattern.compile("summary=(\\d+)");
        Pattern rapPattern = Pattern.compile("rap=(\\d+)");

        System.out.println("=== НАЧИНАЮ СКАНИРОВАНИЕ И ПРОВЕРКУ БАЗЫ ===\n");

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || !line.contains("|")) continue;

                String[] mainParts = line.split("\\|", 3);
                if (mainParts.length < 3) continue;

                String credentialsPart = mainParts[0].trim();
                String infoPart = mainParts[1].trim();
                String cookiePart = mainParts[2].trim();

                if (cookiePart.startsWith("|")) {
                    cookiePart = cookiePart.substring(1).trim();
                }

                String[] creds = credentialsPart.split(":", 4);

                if (creds.length == 4) {
                    String login = creds[0].trim();
                    String password = creds[1].trim();
                    String email = creds[2].trim();
                    String emailPassword = creds[3].trim();

                    int robux = parseNumber(robuxPattern, infoPart);
                    int summary = parseNumber(summaryPattern, infoPart);
                    int rap = parseNumber(rapPattern, infoPart);

                    System.out.println("⏳ Проверяю аккаунт " + login + "...");

                    // 1. Проверяем валидность аккаунта
                    boolean isAlive = checkCookieValidity(cookiePart);
                    boolean hasVoice = false;

                    // 2. Если аккаунт живой, проверяем на нем Войс-Чат
                    if (isAlive) {
                        hasVoice = checkVoiceChatEnabled(cookiePart);
                    }

                    // Создаем объект аккаунта со всеми данными
                    RobloxAccount acc = new RobloxAccount(login, password, email, emailPassword, robux, summary, rap, isAlive, hasVoice);

                    // Распределяем по спискам
                    if (isAlive) {
                        aliveAccounts.add(acc);
                    } else {
                        deadAccounts.add(acc);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
        }

        // ================= ВЫВОД РЕЗУЛЬТАТОВ =================

        System.out.println("\n==================================================");
        System.out.println("🟢🟢🟢 СПИСОК ЖИВЫХ АККАУНТОВ (ВАЛИД) 🟢🟢🟢");
        System.out.println("==================================================");

        if (aliveAccounts.isEmpty()) {
            System.out.println("Живых аккаунтов не найдено. ❌");
        } else {
            for (RobloxAccount acc : aliveAccounts) {
                System.out.println(acc);
            }
        }

        System.out.println("\n==================================================");
        System.out.println("🔴🔴🔴 СПИСОК МЁРТВЫХ АККАУНТОВ (НЕВАЛИД) 🔴🔴🔴");
        System.out.println("==================================================");

        if (deadAccounts.isEmpty()) {
            System.out.println("Мёртвых аккаунтов нет, вся база валидна! 🎉");
        } else {
            for (RobloxAccount acc : deadAccounts) {
                System.out.println(acc);
            }
        }

        System.out.println("\n=== ПРОВЕРКА ПОЛНОСТЬЮ ЗАВЕРШЕНА ===");
        System.out.println("Всего живых: " + aliveAccounts.size() + " | Всего мёртвых: " + deadAccounts.size());
    }

    private static int parseNumber(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    private static boolean checkCookieValidity(String cookie) {
        String urlString = "https://users.roblox.com/v1/users/authenticated";
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Cookie", ".ROBLOSECURITY=" + cookie);
            connection.setRequestProperty("Accept", "application/json");
            return connection.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean checkVoiceChatEnabled(String cookie) {
        String urlString = "https://voice.roblox.com/v1/settings";
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Cookie", ".ROBLOSECURITY=" + cookie);
            connection.setRequestProperty("Accept", "application/json");

            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String jsonResponse = response.toString();
                return jsonResponse.contains("\"isVoiceEnabled\":true");
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}