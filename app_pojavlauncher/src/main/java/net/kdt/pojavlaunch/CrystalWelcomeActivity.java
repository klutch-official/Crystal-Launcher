package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.greecroafto.crystal.R;

public class CrystalWelcomeActivity extends Activity {

    public static final String EXTRA_LOGIN_CHOICE = "crystal.login.choice";
    public static final String LOGIN_LOCAL = "local";
    public static final String LOGIN_ELYBY = "elyby";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crystal_welcome);

        Button phoneButton = findViewById(R.id.button_continue_phone);
        Button elyByButton = findViewById(R.id.button_continue_elyby);

        TextView termsButton = findViewById(R.id.button_terms);
        TextView privacyButton = findViewById(R.id.button_privacy);

        phoneButton.setOnClickListener(v -> continueToSetup(LOGIN_LOCAL));
        elyByButton.setOnClickListener(v -> continueToSetup(LOGIN_ELYBY));

        termsButton.setOnClickListener(v ->
                startActivity(new Intent(this, TermsActivity.class)));

        privacyButton.setOnClickListener(v ->
                startActivity(new Intent(this, CrystalPrivacyActivity.class)));
    }

    private void continueToSetup(String loginChoice) {
        Intent intent = new Intent(this, TestStorageActivity.class);
        intent.putExtra(EXTRA_LOGIN_CHOICE, loginChoice);
        startActivity(intent);
        finish();
    }
}
