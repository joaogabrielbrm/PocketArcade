package com.example.pocketarcade;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketarcade.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private boolean navigationPending;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLog.lifecycle("MainActivity", "onCreate");
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.enterButton.setOnClickListener(view -> enterArcade());
        binding.nicknameInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                enterArcade();
                return true;
            }
            return false;
        });
    }

    private void enterArcade() {
        String nickname = binding.nicknameInput.getText().toString().trim();
        if (nickname.isEmpty()) {
            binding.nicknameInput.setError(getString(R.string.nickname_required));
            binding.nicknameInput.requestFocus();
            return;
        }
        if (nickname.length() < 3) {
            binding.nicknameInput.setError(getString(R.string.nickname_invalid));
            binding.nicknameInput.requestFocus();
            return;
        }
        if (navigationPending) return;

        navigationPending = true;
        binding.enterButton.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(120)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.enterButton.setScaleX(1f);
                        binding.enterButton.setScaleY(1f);
                        Intent intent = new Intent(MainActivity.this, ChallengeCenterActivity.class);
                        intent.putExtra(AppContract.EXTRA_PLAYER_NAME, nickname);
                        startActivity(intent);
                        navigationPending = false;
                    }
                });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String lastModule = intent.getStringExtra(AppContract.EXTRA_LAST_MODULE);
        if (lastModule != null) {
            binding.nicknameInput.setText("");
            Toast.makeText(this, getString(R.string.session_closed_after, lastModule), Toast.LENGTH_LONG).show();
        }
        navigationPending = false;
    }

    @Override protected void onResume() { super.onResume(); ActivityLog.lifecycle("MainActivity", "onResume"); }
    @Override protected void onStop() { ActivityLog.lifecycle("MainActivity", "onStop"); super.onStop(); }
    @Override protected void onDestroy() { ActivityLog.lifecycle("MainActivity", "onDestroy"); super.onDestroy(); }
}
