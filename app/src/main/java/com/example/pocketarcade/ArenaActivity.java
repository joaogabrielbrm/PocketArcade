package com.example.pocketarcade;

import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketarcade.databinding.ActivityArenaBinding;

public class ArenaActivity extends AppCompatActivity {
    private static final int TARGET_WINS = 2;
    private final String[] moveNames = new String[3];
    private final String[] moveSymbols = {"✊", "✋", "✌"};
    private ActivityArenaBinding binding;
    private MediaPlayer winPlayer;
    private MediaPlayer otherPlayer;
    private int playerScore;
    private int arcadeScore;
    private boolean matchFinished;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLog.lifecycle("ArenaActivity", "onCreate");
        binding = ActivityArenaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        moveNames[0] = getString(R.string.choose_rock);
        moveNames[1] = getString(R.string.choose_paper);
        moveNames[2] = getString(R.string.choose_scissors);
        winPlayer = MediaPlayer.create(this, R.raw.sound_win);
        otherPlayer = MediaPlayer.create(this, R.raw.sound_tap);

        binding.backButton.setOnClickListener(view -> finish());
        binding.closeSessionButton.setOnClickListener(view -> AppContract.endSession(this, getString(R.string.arena_title)));
        binding.rockButton.setOnClickListener(view -> playRound(0));
        binding.paperButton.setOnClickListener(view -> playRound(1));
        binding.scissorsButton.setOnClickListener(view -> playRound(2));
        binding.newMatchButton.setOnClickListener(view -> resetMatch());
    }

    private void playRound(int playerMove) {
        if (matchFinished) return;
        int arcadeMove = (int) (Math.random() * moveNames.length);
        binding.playerMove.setText(moveSymbols[playerMove]);
        binding.playerMoveName.setText(moveNames[playerMove]);
        binding.deviceMove.setText(moveSymbols[arcadeMove]);
        binding.deviceMoveName.setText(moveNames[arcadeMove]);

        boolean playerWonRound = false;
        boolean tie = playerMove == arcadeMove;
        if (!tie) {
            playerWonRound = (playerMove - arcadeMove + moveNames.length) % moveNames.length == 1;
            if (playerWonRound) playerScore++;
            else arcadeScore++;
        }

        binding.scoreValue.setText(getString(R.string.score_format, playerScore, arcadeScore));
        if (tie) {
            binding.roundResult.setText(R.string.tie_result);
            playEffect(otherPlayer);
        } else if (playerWonRound) {
            binding.roundResult.setText(R.string.win_round);
            playEffect(winPlayer);
        } else {
            binding.roundResult.setText(R.string.lose_round);
            playEffect(otherPlayer);
        }
        animateRound();

        if (playerScore == TARGET_WINS || arcadeScore == TARGET_WINS) {
            matchFinished = true;
            binding.roundResult.setText(playerScore == TARGET_WINS ? R.string.match_won : R.string.match_lost);
            binding.rockButton.setEnabled(false);
            binding.paperButton.setEnabled(false);
            binding.scissorsButton.setEnabled(false);
        }
    }

    private void animateRound() {
        binding.playerMove.animate().cancel();
        binding.deviceMove.animate().cancel();
        binding.playerMove.setScaleX(0.7f);
        binding.playerMove.setScaleY(0.7f);
        binding.deviceMove.setScaleX(0.7f);
        binding.deviceMove.setScaleY(0.7f);
        binding.playerMove.animate().scaleX(1f).scaleY(1f).setDuration(460).start();
        binding.deviceMove.animate().scaleX(1f).scaleY(1f).setDuration(460).start();
        binding.roundResult.setAlpha(0.25f);
        binding.roundResult.animate().alpha(1f).setDuration(460).start();
    }

    private void playEffect(MediaPlayer player) {
        if (player == null) return;
        if (player.isPlaying()) player.pause();
        player.seekTo(0);
        player.start();
    }

    private void pauseAudio() {
        if (winPlayer != null && winPlayer.isPlaying()) winPlayer.pause();
        if (otherPlayer != null && otherPlayer.isPlaying()) otherPlayer.pause();
    }

    private void resetMatch() {
        pauseAudio();
        if (winPlayer != null) winPlayer.seekTo(0);
        if (otherPlayer != null) otherPlayer.seekTo(0);
        playerScore = 0;
        arcadeScore = 0;
        matchFinished = false;
        binding.scoreValue.setText(getString(R.string.score_format, playerScore, arcadeScore));
        binding.playerMove.setText("?");
        binding.deviceMove.setText("?");
        binding.playerMoveName.setText("—");
        binding.deviceMoveName.setText("—");
        binding.roundResult.setText(R.string.arena_idle);
        binding.rockButton.setEnabled(true);
        binding.paperButton.setEnabled(true);
        binding.scissorsButton.setEnabled(true);
    }

    @Override protected void onResume() { super.onResume(); ActivityLog.lifecycle("ArenaActivity", "onResume"); }
    @Override protected void onStop() { pauseAudio(); ActivityLog.lifecycle("ArenaActivity", "onStop"); super.onStop(); }
    @Override protected void onDestroy() {
        ActivityLog.lifecycle("ArenaActivity", "onDestroy");
        pauseAudio();
        if (winPlayer != null) { winPlayer.release(); winPlayer = null; }
        if (otherPlayer != null) { otherPlayer.release(); otherPlayer = null; }
        super.onDestroy();
    }
}
