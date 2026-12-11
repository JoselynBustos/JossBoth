package mx.joss.bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class BotJoss extends TelegramLongPollingBot {

    private final ProcesadorMensajes procesador = new ProcesadorMensajes();

    @Override
    public String getBotUsername() {
        return "biblioteca_joss_bot";
    }

    @Override
    public String getBotToken() {
        try {
            return Files.readString(localizarArchivo("token.txt"), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new RuntimeException("Falta el archivo token.txt dentro de la carpeta bot-joss.");
        }
    }

    static Path localizarArchivo(String nombreArchivo) {
        Path local = Path.of(nombreArchivo);
        if (Files.exists(local)) {
            return local;
        }
        Path subcarpeta = Path.of("bot-joss", nombreArchivo);
        if (Files.exists(subcarpeta)) {
            return subcarpeta;
        }
        return local;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        String chatId = update.getMessage().getChatId().toString();
        String entrada = update.getMessage().getText();

        String salida = procesador.procesar(entrada);
        try {
            execute(new SendMessage(chatId, salida));
        } catch (TelegramApiException e) {
            System.err.println("Error enviando mensaje a Telegram: " + e.getMessage());
        }
    }
}
