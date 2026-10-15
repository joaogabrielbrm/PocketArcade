package com.example.pocketarcade;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.pocketarcade.databinding.ActivityRandomizerBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomizerActivity extends AppCompatActivity {
    private final List<RandomItem> items = new ArrayList<>();
    private final Random random = new Random();
    private ActivityRandomizerBinding binding;
    private RandomizerAdapter adapter;
    private MediaPlayer drawPlayer;
    private boolean showingGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLog.lifecycle("RandomizerActivity", "onCreate");
        binding = ActivityRandomizerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.backButton.setOnClickListener(view -> finish());
        binding.closeSessionButton.setOnClickListener(view -> AppContract.endSession(this, getString(R.string.randomizer_title)));
        binding.categorySpinner.setAdapter(createCategoryAdapter());
        addSampleItems();
        adapter = new RandomizerAdapter(items, this::removeItem);
        binding.itemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.itemsRecyclerView.setAdapter(adapter);
        updateEmptyState();
        drawPlayer = MediaPlayer.create(this, R.raw.sound_win);

        binding.addButton.setOnClickListener(view -> addItem());
        binding.drawButton.setOnClickListener(view -> drawItem());
        binding.toggleLayoutButton.setOnClickListener(view -> toggleLayout());
    }

    private ArrayAdapter<String> createCategoryAdapter() {
        String[] categoryNames = getResources().getStringArray(R.array.categories);
        ArrayAdapter<String> categories = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, categoryNames) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView label = (TextView) super.getView(position, convertView, parent);
                label.setTextColor(ContextCompat.getColor(RandomizerActivity.this, R.color.text_primary));
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setPadding(8, 0, 8, 0);
                return label;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                TextView label = (TextView) super.getDropDownView(position, convertView, parent);
                label.setTextColor(ContextCompat.getColor(RandomizerActivity.this, R.color.text_primary));
                label.setBackgroundColor(ContextCompat.getColor(RandomizerActivity.this, R.color.surface_raised));
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setPadding(16, 14, 16, 14);
                return label;
            }
        };
        categories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return categories;
    }

    private void addSampleItems() {
        addSamples(R.array.sample_movies, getStringArrayItem(R.array.categories, 0));
        addSamples(R.array.sample_foods, getStringArrayItem(R.array.categories, 1));
        addSamples(R.array.sample_places, getStringArrayItem(R.array.categories, 2));
        addSamples(R.array.sample_challenges, getStringArrayItem(R.array.categories, 3));
    }

    private void addSamples(int arrayId, String category) {
        for (String value : getResources().getStringArray(arrayId)) items.add(new RandomItem(value, category));
    }

    private String getStringArrayItem(int arrayId, int index) {
        return getResources().getStringArray(arrayId)[index];
    }

    private void addItem() {
        String value = binding.itemInput.getText().toString().trim();
        if (value.isEmpty()) {
            binding.itemInput.setError(getString(R.string.item_required));
            binding.itemInput.requestFocus();
            Toast.makeText(this, R.string.item_required, Toast.LENGTH_SHORT).show();
            return;
        }
        binding.itemInput.setError(null);
        String category = String.valueOf(binding.categorySpinner.getSelectedItem());
        int insertedPosition = items.size();
        items.add(new RandomItem(value, category));
        adapter.notifyItemInserted(insertedPosition);
        binding.itemsRecyclerView.scrollToPosition(insertedPosition);
        binding.itemInput.setText("");
        updateEmptyState();
        Toast.makeText(this, R.string.item_added, Toast.LENGTH_SHORT).show();
    }

    private void removeItem(int position) {
        if (position < 0 || position >= items.size()) return;
        items.remove(position);
        adapter.notifyItemRemoved(position);
        updateEmptyState();
        Toast.makeText(this, R.string.item_deleted, Toast.LENGTH_SHORT).show();
    }

    private void updateEmptyState() {
        binding.emptyState.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        binding.itemsRecyclerView.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void toggleLayout() {
        showingGrid = !showingGrid;
        if (showingGrid) {
            binding.itemsRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            binding.toggleLayoutButton.setText(R.string.toggle_layout_grid);
        } else {
            binding.itemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            binding.toggleLayoutButton.setText(R.string.toggle_layout_list);
        }
    }

    private void drawItem() {
        String selectedCategory = String.valueOf(binding.categorySpinner.getSelectedItem());
        List<RandomItem> matchingItems = new ArrayList<>();
        for (RandomItem item : items) {
            if (item.category.equals(selectedCategory)) matchingItems.add(item);
        }
        if (matchingItems.isEmpty()) {
            Toast.makeText(this, R.string.draw_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        RandomItem selected = matchingItems.get(random.nextInt(matchingItems.size()));
        binding.drawResult.setText(getString(R.string.draw_result, selected.value));
        binding.resultCard.setAlpha(0f);
        binding.resultCard.setScaleX(0.94f);
        binding.resultCard.setScaleY(0.94f);
        binding.resultCard.setVisibility(View.VISIBLE);
        binding.resultCard.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(430).start();
        playDrawSound();
    }

    private void playDrawSound() {
        if (drawPlayer == null) return;
        if (drawPlayer.isPlaying()) drawPlayer.pause();
        drawPlayer.seekTo(0);
        drawPlayer.start();
    }

    private void pauseAudio() {
        if (drawPlayer != null && drawPlayer.isPlaying()) drawPlayer.pause();
    }

    @Override protected void onResume() { super.onResume(); ActivityLog.lifecycle("RandomizerActivity", "onResume"); }
    @Override protected void onStop() { pauseAudio(); ActivityLog.lifecycle("RandomizerActivity", "onStop"); super.onStop(); }
    @Override protected void onDestroy() {
        ActivityLog.lifecycle("RandomizerActivity", "onDestroy");
        pauseAudio();
        if (drawPlayer != null) { drawPlayer.release(); drawPlayer = null; }
        super.onDestroy();
    }
}
