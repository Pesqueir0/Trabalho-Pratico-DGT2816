package br.com.doma.assistente;

import android.app.Notification;
import android.content.Intent;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.speech.tts.TextToSpeech;

/** Lê novas notificações em voz alta quando o usuário habilita explicitamente o recurso. */
public final class DomaNotificationListenerService extends NotificationListenerService {
    public static final String PREFS = "doma_preferences";
    public static final String KEY_READ_NOTIFICATIONS = "read_notifications";
    public static final String ACTION_NOTIFICATION_READ =
            "br.com.doma.assistente.NOTIFICATION_READ";

    private SpeechHelper speechHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        speechHelper = new SpeechHelper(this);
    }

    @Override
    public void onNotificationPosted(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null
                || getPackageName().equals(statusBarNotification.getPackageName())
                || !getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean(KEY_READ_NOTIFICATIONS, false)) {
            return;
        }

        Notification notification = statusBarNotification.getNotification();
        if (notification == null) {
            return;
        }

        CharSequence title = notification.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = notification.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (text == null || text.toString().isBlank()) {
            return;
        }

        String spoken = title == null || title.toString().isBlank()
                ? "Nova notificação. " + text
                : "Notificação de " + title + ". " + text;
        speechHelper.speak(spoken, TextToSpeech.QUEUE_ADD);
        sendBroadcast(new Intent(ACTION_NOTIFICATION_READ).setPackage(getPackageName()));
    }

    @Override
    public void onDestroy() {
        if (speechHelper != null) {
            speechHelper.shutdown();
        }
        super.onDestroy();
    }
}
