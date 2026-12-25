package com.example.audiorecorderpro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** PIN entry screen shown when App Lock is on. */
public class LockActivity extends AppCompatActivity {

    static final String EXTRA_NEXT = "extra_next";
    private static final int MAX_FAILS = 5;
    private static final long LOCKOUT_MS = 30_000L;

    private EditText etPin;
    private TextView tvError;
    private android.widget.ImageView dot1, dot2, dot3, dot4;

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SettingsActivity.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        // If lock is disabled OR already unlocked in this process → go straight to destination.
        if (!AppLock.isEnabled(this) || AppLock.unlocked) {
            proceed();
            return;
        }

        setContentView(R.layout.activity_lock);
        etPin   = findViewById(R.id.etPin);
        tvError = findViewById(R.id.tvPinError);
        dot1    = findViewById(R.id.dot1);
        dot2    = findViewById(R.id.dot2);
        dot3    = findViewById(R.id.dot3);
        dot4    = findViewById(R.id.dot4);

        // Update the 4 visual dots as the user types.
        etPin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                int len = s.length();
                updateDots(len);
                // Auto-submit when 4 digits entered.
                if (len == 4) tryUnlock();
            }
        });

        etPin.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tryUnlock();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnUnlock).setOnClickListener(v -> tryUnlock());

        // Auto-show keyboard.
        etPin.postDelayed(() -> {
            etPin.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(etPin, InputMethodManager.SHOW_IMPLICIT);
        }, 150);
    }

    private void updateDots(int filled) {
        int active   = getResources().getColor(R.color.app_primary, getTheme());
        int inactive = getResources().getColor(R.color.app_text_secondary, getTheme());
        dot1.setColorFilter(filled >= 1 ? active : inactive);
        dot2.setColorFilter(filled >= 2 ? active : inactive);
        dot3.setColorFilter(filled >= 3 ? active : inactive);
        dot4.setColorFilter(filled >= 4 ? active : inactive);
    }

    private void tryUnlock() {
        SharedPreferences p = RecorderUtils.prefs(this);
        long until = p.getLong(AppLock.KEY_UNTIL, 0L);
        long now   = System.currentTimeMillis();
        if (until > now) {
            showError("Too many attempts. Try again in " + ((until - now) / 1000 + 1) + " s.");
            return;
        }
        String pin = etPin.getText().toString();
        if (pin.length() != 4) {
            showError("Enter your 4-digit PIN.");
            return;
        }
        if (AppLock.verify(this, pin)) {
            p.edit().putInt(AppLock.KEY_FAILS, 0).remove(AppLock.KEY_UNTIL).apply();
            AppLock.unlocked = true;
            proceed();
        } else {
            int fails = p.getInt(AppLock.KEY_FAILS, 0) + 1;
            SharedPreferences.Editor e = p.edit().putInt(AppLock.KEY_FAILS, fails);
            if (fails >= MAX_FAILS) {
                e.putInt(AppLock.KEY_FAILS, 0).putLong(AppLock.KEY_UNTIL, now + LOCKOUT_MS);
                showError("Too many attempts. Try again in 30 seconds.");
            } else {
                showError("Incorrect PIN. " + (MAX_FAILS - fails) + " attempts left.");
            }
            e.apply();
            etPin.setText("");
            updateDots(0);
        }
    }

    private void showError(String message) {
        UiUtil.styleBadge(tvError, UiUtil.STATUS_FAILED, message);
        tvError.setVisibility(android.view.View.VISIBLE);
    }

    @SuppressWarnings("deprecation")
    private void proceed() {
        // Always start the destination and finish this screen cleanly.
        Intent next = getIntent().getParcelableExtra(EXTRA_NEXT);
        if (next == null) {
            next = new Intent(this, MainActivity.class);
        }
        // Ensure a clean back-stack: destination is at the top, nothing behind it.
        next.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(next);
        finish();
    }
}
