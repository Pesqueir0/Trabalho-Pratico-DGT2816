package br.com.doma.assistente;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import java.util.Locale;

/** Encapsula o TextToSpeech e trata sua inicialização assíncrona. */
public final class SpeechHelper implements TextToSpeech.OnInitListener {
    private final Context context;
    private final TextToSpeech textToSpeech;
    private String pendingText;
    private boolean ready;

    public SpeechHelper(Context context) {
        this.context = context.getApplicationContext();
        textToSpeech = new TextToSpeech(this.context, this);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) {
            Toast.makeText(context, "Não foi possível iniciar a síntese de voz.", Toast.LENGTH_LONG).show();
            return;
        }

        int result = textToSpeech.setLanguage(new Locale("pt", "BR"));
        ready = result != TextToSpeech.LANG_MISSING_DATA
                && result != TextToSpeech.LANG_NOT_SUPPORTED;
        textToSpeech.setSpeechRate(0.95f);

        if (ready && pendingText != null) {
            String text = pendingText;
            pendingText = null;
            speak(text, TextToSpeech.QUEUE_FLUSH);
        } else if (!ready) {
            Toast.makeText(context, "Instale uma voz em português no dispositivo.", Toast.LENGTH_LONG).show();
        }
    }

    public void speak(String text) {
        speak(text, TextToSpeech.QUEUE_FLUSH);
    }

    public void speak(String text, int queueMode) {
        if (text == null || text.isBlank()) {
            return;
        }
        if (!ready) {
            pendingText = text;
            return;
        }
        textToSpeech.speak(text, queueMode, null, "doma-" + System.nanoTime());
    }

    public void shutdown() {
        textToSpeech.stop();
        textToSpeech.shutdown();
    }
}
