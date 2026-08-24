package br.com.doma.assistente;

import java.text.Normalizer;
import java.util.Locale;

/** Converte frases reconhecidas em ações previsíveis do assistente. */
public final class CommandInterpreter {
    public enum Action {
        READ_MESSAGE,
        SAVE_AND_READ_MESSAGE,
        SAFETY_ALERT,
        INSTRUCTIONS,
        OPEN_BLUETOOTH,
        ENABLE_NOTIFICATIONS,
        DISABLE_NOTIFICATIONS,
        UNKNOWN
    }

    public record Result(Action action, String argument) { }

    private CommandInterpreter() { }

    public static Result interpret(String spokenText) {
        if (spokenText == null || spokenText.isBlank()) {
            return new Result(Action.UNKNOWN, "");
        }

        String normalized = normalize(spokenText);
        if (normalized.startsWith("ditar mensagem ")) {
            String message = spokenText.substring(spokenText.toLowerCase(Locale.ROOT)
                    .indexOf("mensagem") + "mensagem".length()).trim();
            return new Result(Action.SAVE_AND_READ_MESSAGE, message);
        }
        if (containsAny(normalized, "emergencia", "alerta", "perigo")) {
            return new Result(Action.SAFETY_ALERT, "");
        }
        if (containsAny(normalized, "instrucao", "instrucoes", "ajuda")) {
            return new Result(Action.INSTRUCTIONS, "");
        }
        if (normalized.contains("bluetooth")) {
            return new Result(Action.OPEN_BLUETOOTH, "");
        }
        if (containsAny(normalized, "desativar notificacoes", "parar notificacoes")) {
            return new Result(Action.DISABLE_NOTIFICATIONS, "");
        }
        if (containsAny(normalized, "ativar notificacoes", "ler notificacoes")) {
            return new Result(Action.ENABLE_NOTIFICATIONS, "");
        }
        if (containsAny(normalized, "ler mensagem", "ouvir mensagem", "mensagem")) {
            return new Result(Action.READ_MESSAGE, "");
        }
        return new Result(Action.UNKNOWN, "");
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private static boolean containsAny(String value, String... options) {
        for (String option : options) {
            if (value.contains(option)) {
                return true;
            }
        }
        return false;
    }
}
