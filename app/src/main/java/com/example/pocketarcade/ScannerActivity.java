package com.example.pocketarcade;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketarcade.databinding.ActivityScannerBinding;

import java.text.Normalizer;
import java.util.Locale;

public class ScannerActivity extends AppCompatActivity {
    private ActivityScannerBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLog.lifecycle("ScannerActivity", "onCreate");
        binding = ActivityScannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.resultsPanel.setVisibility(View.GONE);

        binding.backButton.setOnClickListener(view -> finish());
        binding.closeSessionButton.setOnClickListener(view -> AppContract.endSession(this, getString(R.string.scanner_title)));
        binding.analyzeButton.setOnClickListener(view -> analyze());
        binding.clearButton.setOnClickListener(view -> clear());
    }

    private void analyze() {
        String text = binding.messageInput.getText().toString().trim();
        if (text.length() < 3) {
            binding.messageInput.setError(getString(R.string.scanner_invalid));
            binding.messageInput.requestFocus();
            Toast.makeText(this, R.string.scanner_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        binding.messageInput.setError(null);

        String withoutWhitespace = text.replaceAll("\\s+", "");
        String trimmed = text.trim();
        String[] words = trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+");
        String normalized = Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        int vowels = 0;
        for (int index = 0; index < normalized.length(); index++) {
            char character = normalized.charAt(index);
            if (character >= 'a' && character <= 'z' && "aeiou".indexOf(character) >= 0) vowels++;
        }

        String palindromeCandidate = text.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        String reversedCandidate = new StringBuilder(palindromeCandidate).reverse().toString();
        binding.characterCount.setText(String.valueOf(withoutWhitespace.length()));
        binding.wordCount.setText(String.valueOf(words.length));
        binding.vowelCount.setText(String.valueOf(vowels));
        binding.reversedText.setText(new StringBuilder(text).reverse().toString());
        binding.palindromeValue.setText(palindromeCandidate.equals(reversedCandidate) ? R.string.yes : R.string.no);

        binding.resultsPanel.setAlpha(0f);
        binding.resultsPanel.setTranslationY(12f);
        binding.resultsPanel.setVisibility(View.VISIBLE);
        binding.resultsPanel.animate().alpha(1f).translationY(0f).setDuration(430).start();
    }

    private void clear() {
        binding.messageInput.setText("");
        binding.messageInput.setError(null);
        binding.resultsPanel.setVisibility(View.GONE);
        binding.messageInput.requestFocus();
    }

    @Override protected void onResume() { super.onResume(); ActivityLog.lifecycle("ScannerActivity", "onResume"); }
    @Override protected void onStop() { ActivityLog.lifecycle("ScannerActivity", "onStop"); super.onStop(); }
    @Override protected void onDestroy() { ActivityLog.lifecycle("ScannerActivity", "onDestroy"); super.onDestroy(); }
}
