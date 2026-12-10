package com.example.pocketarcade;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketarcade.databinding.ActivityCenterBinding;

public class ChallengeCenterActivity extends AppCompatActivity {
    private ActivityCenterBinding binding;
    private String playerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLog.lifecycle("ChallengeCenterActivity", "onCreate");
        binding = ActivityCenterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        playerName = getIntent().getStringExtra(AppContract.EXTRA_PLAYER_NAME);
        if (playerName == null || playerName.trim().isEmpty()) playerName = getString(R.string.app_name);
        binding.greeting.setText(getString(R.string.hello_player, playerName));

        animateCards();
        binding.openScanner.setOnClickListener(view -> openChallenge(ScannerActivity.class));
        binding.openArena.setOnClickListener(view -> openChallenge(ArenaActivity.class));
        binding.openCode.setOnClickListener(view -> openChallenge(SecretCodeActivity.class));
        binding.openRandomizer.setOnClickListener(view -> openChallenge(RandomizerActivity.class));
        binding.closeSession.setOnClickListener(view -> AppContract.endSession(this, getString(R.string.center_kicker)));
    }

    private void animateCards() {
        View[] cards = {binding.scannerCard, binding.arenaCard, binding.codeCard, binding.randomCard};
        for (int index = 0; index < cards.length; index++) {
            Animation animation = AnimationUtils.loadAnimation(this, R.anim.card_enter);
            animation.setStartOffset(index * 85L);
            cards[index].startAnimation(animation);
        }
    }

    private void openChallenge(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.putExtra(AppContract.EXTRA_PLAYER_NAME, playerName);
        startActivity(intent);
    }

    @Override protected void onResume() { super.onResume(); ActivityLog.lifecycle("ChallengeCenterActivity", "onResume"); }
    @Override protected void onStop() { ActivityLog.lifecycle("ChallengeCenterActivity", "onStop"); super.onStop(); }
    @Override protected void onDestroy() { ActivityLog.lifecycle("ChallengeCenterActivity", "onDestroy"); super.onDestroy(); }
}
