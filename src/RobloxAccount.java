public class RobloxAccount {
    private final String login;
    private final String password;
    private final String email;
    private final String emailPassword;
    private final int robux;
    private final int summary;
    private final int rap;
    private final boolean isAlive;
    private final boolean hasVoiceChat; // Добавили проверку войс-чата
    private final double estimatedPrice;

    public RobloxAccount(String login, String password, String email, String emailPassword,
                         int robux, int summary, int rap, boolean isAlive, boolean hasVoiceChat) {
        this.login = login;
        this.password = password;
        this.email = email;
        this.emailPassword = emailPassword;
        this.robux = robux;
        this.summary = summary;
        this.rap = rap;
        this.isAlive = isAlive;
        this.hasVoiceChat = hasVoiceChat;
        this.estimatedPrice = isAlive ? calculatePrice() : 0.0;
    }

    private double calculatePrice() {
        double pricePerRobux = 0.5;
        double pricePerRap = 0.4;
        double pricePerSummary = 0.05;
        double basePrice = 20.0;

        // Аккаунты с работающим войс-чатом ценятся на FunPay сильнее,
        // поэтому за наличие голоса накинем к цене сразу 50 рублей бонуса!
        double voiceBonus = this.hasVoiceChat ? 50.0 : 0.0;

        double calculated = basePrice + (this.robux * pricePerRobux) + (this.rap * pricePerRap) +
                (this.summary * pricePerSummary) + voiceBonus;

        return Math.round(calculated * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        String statusLabel = isAlive ? "🟢 ЖИВОЙ (Валид)" : "🔴 МЕРТВЫЙ (Невалид)";
        String voiceLabel = hasVoiceChat ? "🎙️ ДОСТУПЕН (13+ / Включен)" : "🔇 Отсутствует или заблокирован";

        return String.format(
                "Пользователь: %s [%s]\n" +
                        "  └─ Пароль: %s\n" +
                        "  └─ Почта: %s (Пароль: %s)\n" +
                        "  └─ 🎙️ ВОЙС-ЧАТ: %s\n" + // Новая строчка
                        "  └─ 👑 Стоимость лимиток (RAP): %d R$\n" +
                        "  └─ 🎒 Ценность инвентаря (Summary): %d\n" +
                        "  └─ Баланс: %d Робуксов\n" +
                        "  └─ 💰 ПРИМЕРНАЯ ЦЕНА: %.2f руб.\n" +
                        "--------------------------------------------------",
                login, statusLabel, password, email, emailPassword, voiceLabel, rap, summary, robux, estimatedPrice
        );
    }
}