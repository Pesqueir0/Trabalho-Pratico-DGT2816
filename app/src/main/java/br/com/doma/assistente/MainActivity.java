package br.com.doma.assistente;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public final class MainActivity extends Activity implements AudioHelper.Listener {
    private static final int REQUEST_RECORD_AUDIO = 100;
    private static final int REQUEST_SPEECH = 101;
    private static final String KEY_LAST_MESSAGE = "last_message";
    private static final String DEFAULT_MESSAGE =
            "Reunião da equipe às 14 horas, na sala principal.";
    private static final String SAFETY_MESSAGE =
            "Alerta de segurança. Mantenha a calma, afaste-se da área de risco e siga a rota de emergência indicada pela equipe responsável.";
    private static final String INSTRUCTION_MESSAGE =
            "Instruções. Para ouvir uma mensagem, toque em ouvir mensagem. Para pedir ajuda, toque em comando de voz e diga alerta, instruções, bluetooth ou ler mensagem.";

    private AudioHelper audioHelper;
    private SpeechHelper speechHelper;
    private SharedPreferences preferences;
    private TextView speakerStatus;
    private TextView bluetoothStatus;
    private TextView messageText;
    private TextView notificationStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(DomaNotificationListenerService.PREFS, MODE_PRIVATE);
        speechHelper = new SpeechHelper(this);
        audioHelper = new AudioHelper(this, this);

        bindViews();
        bindActions();
        showStoredMessage();
        updateNotificationStatus();
    }

    private void bindViews() {
        speakerStatus = findViewById(R.id.speakerStatus);
        bluetoothStatus = findViewById(R.id.bluetoothStatus);
        messageText = findViewById(R.id.messageText);
        notificationStatus = findViewById(R.id.notificationStatus);
    }

    private void bindActions() {
        findViewById(R.id.speakMessageButton).setOnClickListener(view -> speakStoredMessage());
        findViewById(R.id.voiceCommandButton).setOnClickListener(view -> beginVoiceCommand());
        findViewById(R.id.alertButton).setOnClickListener(view -> playSafetyAlert());
        findViewById(R.id.instructionsButton).setOnClickListener(
                view -> speechHelper.speak(INSTRUCTION_MESSAGE));
        findViewById(R.id.bluetoothButton).setOnClickListener(view -> openBluetoothSettings());
        findViewById(R.id.notificationAccessButton).setOnClickListener(
                view -> openNotificationAccess());
        findViewById(R.id.notificationToggleButton).setOnClickListener(
                view -> toggleNotificationReading());
    }

    @Override
    protected void onStart() {
        super.onStart();
        audioHelper.start();
    }

    @Override
    protected void onStop() {
        audioHelper.stop();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        speechHelper.shutdown();
        super.onDestroy();
    }

    @Override
    public void onAudioOutputsChanged(boolean speakerAvailable, boolean bluetoothAvailable) {
        setStatus(speakerStatus,
                speakerAvailable ? R.string.speaker_available : R.string.speaker_unavailable,
                speakerAvailable);
        setStatus(bluetoothStatus,
                bluetoothAvailable ? R.string.bluetooth_connected : R.string.bluetooth_disconnected,
                bluetoothAvailable);
    }

    private void setStatus(TextView view, int textResource, boolean available) {
        view.setText(textResource);
        view.setTextColor(getColor(available ? R.color.status_ok : R.color.status_off));
    }

    private void showStoredMessage() {
        String message = preferences.getString(KEY_LAST_MESSAGE, DEFAULT_MESSAGE);
        messageText.setText(getString(R.string.message_format, message));
    }

    private void speakStoredMessage() {
        String message = preferences.getString(KEY_LAST_MESSAGE, DEFAULT_MESSAGE);
        speechHelper.speak("Mensagem recebida. " + message);
    }

    private void beginVoiceCommand() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO);
            return;
        }
        launchRecognizer();
    }

    private void launchRecognizer() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga um comando");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        try {
            startActivityForResult(intent, REQUEST_SPEECH);
        } catch (ActivityNotFoundException exception) {
            speechHelper.speak("O reconhecimento de voz não está disponível neste dispositivo.");
            Toast.makeText(this, "Reconhecimento de voz indisponível", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchRecognizer();
            } else {
                Toast.makeText(this,
                        "A permissão do microfone é necessária para comandos de voz.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SPEECH || resultCode != RESULT_OK || data == null) {
            return;
        }
        ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results != null && !results.isEmpty()) {
            executeCommand(CommandInterpreter.interpret(results.get(0)));
        }
    }

    private void executeCommand(CommandInterpreter.Result result) {
        switch (result.action()) {
            case READ_MESSAGE -> speakStoredMessage();
            case SAVE_AND_READ_MESSAGE -> {
                preferences.edit().putString(KEY_LAST_MESSAGE, result.argument()).apply();
                showStoredMessage();
                speechHelper.speak("Mensagem salva. " + result.argument());
            }
            case SAFETY_ALERT -> playSafetyAlert();
            case INSTRUCTIONS -> speechHelper.speak(INSTRUCTION_MESSAGE);
            case OPEN_BLUETOOTH -> openBluetoothSettings();
            case ENABLE_NOTIFICATIONS -> setNotificationReading(true);
            case DISABLE_NOTIFICATIONS -> setNotificationReading(false);
            case UNKNOWN -> speechHelper.speak(
                    "Comando não reconhecido. Diga ler mensagem, alerta, instruções ou bluetooth.");
        }
    }

    private void playSafetyAlert() {
        vibrateAlert();
        keepCpuAwakeBriefly();
        speechHelper.speak(SAFETY_MESSAGE);
    }

    private void vibrateAlert() {
        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
            vibrator = manager == null ? null : manager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createWaveform(
                    new long[]{0, 250, 120, 250, 120, 500}, -1));
        }
    }

    private void keepCpuAwakeBriefly() {
        PowerManager manager = (PowerManager) getSystemService(POWER_SERVICE);
        if (manager != null) {
            PowerManager.WakeLock wakeLock = manager.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK, "DomaAssistente:SafetyAlert");
            wakeLock.acquire(5_000L);
        }
    }

    @SuppressLint("WearRecents")
    private void openBluetoothSettings() {
        Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .putExtra("EXTRA_CONNECTION_ONLY", true)
                .putExtra("EXTRA_CLOSE_ON_CONNECT", true)
                .putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "Configurações Bluetooth indisponíveis", Toast.LENGTH_LONG).show();
        }
    }

    private void openNotificationAccess() {
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "Configuração de notificações indisponível", Toast.LENGTH_LONG).show();
        }
    }

    private void toggleNotificationReading() {
        boolean current = preferences.getBoolean(
                DomaNotificationListenerService.KEY_READ_NOTIFICATIONS, false);
        setNotificationReading(!current);
    }

    private void setNotificationReading(boolean enabled) {
        preferences.edit().putBoolean(
                DomaNotificationListenerService.KEY_READ_NOTIFICATIONS, enabled).apply();
        updateNotificationStatus();
        speechHelper.speak(enabled
                ? "Leitura automática de notificações ativada. Autorize o acesso nas configurações, se necessário."
                : "Leitura automática de notificações desativada.");
    }

    private void updateNotificationStatus() {
        boolean enabled = preferences.getBoolean(
                DomaNotificationListenerService.KEY_READ_NOTIFICATIONS, false);
        setStatus(notificationStatus,
                enabled ? R.string.notification_reading_on : R.string.notification_reading_off,
                enabled);
    }
}
