package br.com.doma.assistente;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Tela de entrada do app: apresenta a foto e libera o acesso ao assistente. */
public final class UnlockActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unlock);

        findViewById(R.id.unlockButton).setOnClickListener(view -> unlock());
        findViewById(R.id.dogPhoto).setOnClickListener(view -> unlock());
    }

    private void unlock() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
