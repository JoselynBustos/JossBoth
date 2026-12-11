package mx.joss.bot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class AplicacionBot {
    public static void main(String[] args) {
        try {
            TelegramBotsApi telegramApi = new TelegramBotsApi(DefaultBotSession.class);
            telegramApi.registerBot(new BotJoss());
            System.out.println("Bot @biblioteca_joss_bot en linea. Ya puedes escribirle en Telegram.");
        } catch (TelegramApiException e) {
            System.err.println("No se pudo iniciar el bot de Telegram: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
