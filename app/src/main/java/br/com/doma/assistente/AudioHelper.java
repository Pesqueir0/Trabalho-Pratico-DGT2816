package br.com.doma.assistente;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Build;
import android.os.Looper;

/** Detecta as saídas de áudio disponíveis e acompanha mudanças em tempo real. */
public final class AudioHelper {
    public interface Listener {
        void onAudioOutputsChanged(boolean speakerAvailable, boolean bluetoothAvailable);
    }

    private final Context context;
    private final AudioManager audioManager;
    private final Listener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean registered;

    private final AudioDeviceCallback callback = new AudioDeviceCallback() {
        @Override
        public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
            notifyListener();
        }

        @Override
        public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
            notifyListener();
        }
    };

    public AudioHelper(Context context, Listener listener) {
        this.context = context.getApplicationContext();
        this.listener = listener;
        this.audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    public boolean audioOutputAvailable(int type) {
        if (audioManager == null || !context.getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_AUDIO_OUTPUT)) {
            return false;
        }

        for (AudioDeviceInfo device : audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            if (device.getType() == type) {
                return true;
            }
        }
        return false;
    }

    public boolean isSpeakerAvailable() {
        return audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER);
    }

    public boolean isBluetoothAvailable() {
        boolean classicBluetooth = audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
                || audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_SCO);
        return classicBluetooth || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && isBluetoothLowEnergyAvailable());
    }

    @TargetApi(Build.VERSION_CODES.S)
    private boolean isBluetoothLowEnergyAvailable() {
        return audioOutputAvailable(AudioDeviceInfo.TYPE_BLE_HEADSET)
                || audioOutputAvailable(AudioDeviceInfo.TYPE_BLE_SPEAKER);
    }

    public void start() {
        if (audioManager != null && !registered) {
            audioManager.registerAudioDeviceCallback(callback, mainHandler);
            registered = true;
        }
        notifyListener();
    }

    public void stop() {
        if (audioManager != null && registered) {
            audioManager.unregisterAudioDeviceCallback(callback);
            registered = false;
        }
    }

    private void notifyListener() {
        mainHandler.post(() -> listener.onAudioOutputsChanged(
                isSpeakerAvailable(), isBluetoothAvailable()));
    }
}
