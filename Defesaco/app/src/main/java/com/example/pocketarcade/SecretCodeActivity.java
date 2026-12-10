package com.example.pocketarcade;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.pocketarcade.databinding.ActivityCodeBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SecretCodeActivity extends AppCompatActivity {
    private static final int MAX_ATTEMPTS = 8;
    private static final int CODE_SIZE = 4;
    private ActivityCodeBinding binding;
    private TextView[] clueTiles;
    private String secretCode;
    private int attempts;
    private long startedAt;
    private boolean roundFinished;
    private final StringBuilder history = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLog.lifecycle("SecretCodeActivity", "onCreate");
        binding = ActivityCodeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        clueTiles = new TextView[]{binding.clue0, binding.clue1, binding.clue2, binding.clue3};

        binding.backButton.setOnClickListener(view -> finish());
        binding.closeSessionButton.setOnClickListener(view -> AppContract.endSession(this, getString(R.string.code_title)));
        binding.tryButton.setOnClickListener(view -> checkGuess());
        binding.newCodeButton.setOnClickListener(view -> startNewRound());
        startNewRound();
    }

    private void startNewRound() {
        List<Character> digits = new ArrayList<>();
        for (char digit = '0'; digit <= '9'; digit++) digits.add(digit);
        Collections.shuffle(digits);
        StringBuilder generated = new StringBuilder(CODE_SIZE);
        for (int index = 0; index < CODE_SIZE; index++) generated.append(digits.get(index));
        secretCode = generated.toString();

        attempts = 0;
        roundFinished = false;
        history.setLength(0);
        startedAt = System.currentTimeMillis();
        binding.codeInput.setText("");
        binding.codeInput.setError(null);
        binding.codeInput.setEnabled(true);
        binding.tryButton.setEnabled(true);
        binding.attemptCounter.setText(getString(R.string.attempt_counter, 1));
        binding.historyText.setText(R.string.history_empty);
        binding.outcomePanel.setVisibility(View.GONE);
        for (TextView tile : clueTiles) {
            tile.setText("•");
            tile.setTextColor(ContextCompat.getColor(this, R.color.muted));
            tile.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.surface_raised)));
        }
    }

    private void checkGuess() {
        if (roundFinished) return;
        String guess = binding.codeInput.getText().toString().trim();
        if (!guess.matches("[0-9]{4}")) {
            binding.codeInput.setError(getString(R.string.code_invalid_length));
            binding.codeInput.requestFocus();
            Toast.makeText(this, R.string.code_invalid_length, Toast.LENGTH_SHORT).show();
            return;
        }
        Set<Character> digits = new HashSet<>();
        for (int index = 0; index < guess.length(); index++) digits.add(guess.charAt(index));
        if (digits.size() != CODE_SIZE) {
            binding.codeInput.setError(getString(R.string.code_invalid_repeat));
            binding.codeInput.requestFocus();
            Toast.makeText(this, R.string.code_invalid_repeat, Toast.LENGTH_SHORT).show();
            return;
        }
        binding.codeInput.setError(null);

        attempts++;
        int exact = 0;
        for (int index = 0; index < CODE_SIZE; index++) {
            char digit = guess.charAt(index);
            TextView tile = clueTiles[index];
            tile.setText(String.valueOf(digit));
            if (secretCode.charAt(index) == digit) {
                exact++;
                setTileColor(tile, R.color.success, R.color.ink);
            } else if (secretCode.indexOf(digit) >= 0) {
                setTileColor(tile, R.color.warning, R.color.ink);
            } else {
                setTileColor(tile, R.color.muted, R.color.white);
            }
        }

        String line = getString(R.string.code_attempt_line, attempts, guess, exact);
        if (history.length() > 0) history.append('\n');
        history.append(line);
        binding.historyText.setText(history.toString());
        binding.attemptCounter.setText(getString(R.string.attempt_counter, Math.min(attempts + 1, MAX_ATTEMPTS)));

        if (guess.equals(secretCode)) {
            finishRound(true);
        } else if (attempts == MAX_ATTEMPTS) {
            finishRound(false);
        }
    }

    private void setTileColor(TextView tile, int background, int foreground) {
        tile.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, background)));
        tile.setTextColor(ContextCompat.getColor(this, foreground));
    }

    private void finishRound(boolean won) {
        roundFinished = true;
        long finishedAt = System.currentTimeMillis();
        long elapsedSeconds = Math.max(0L, (finishedAt - startedAt) / 1000L);
        binding.codeInput.setEnabled(false);
        binding.tryButton.setEnabled(false);
        binding.outcomeMessage.setText(won ? getString(R.string.code_win, attempts) : getString(R.string.code_lose, secretCode));
        binding.outcomeMessage.setTextColor(ContextCompat.getColor(this, won ? R.color.success : R.color.pink));
        binding.elapsedTime.setText(getString(R.string.code_elapsed, elapsedSeconds));
        binding.outcomePanel.setAlpha(0f);
        binding.outcomePanel.setScaleX(0.94f);
        binding.outcomePanel.setScaleY(0.94f);
        binding.outcomePanel.setVisibility(View.VISIBLE);
        binding.outcomePanel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(won ? 550 : 420).start();
    }

    @Override protected void onResume() { super.onResume(); ActivityLog.lifecycle("SecretCodeActivity", "onResume"); }
    @Override protected void onStop() { ActivityLog.lifecycle("SecretCodeActivity", "onStop"); super.onStop(); }
    @Override protected void onDestroy() { ActivityLog.lifecycle("SecretCodeActivity", "onDestroy"); super.onDestroy(); }
}
