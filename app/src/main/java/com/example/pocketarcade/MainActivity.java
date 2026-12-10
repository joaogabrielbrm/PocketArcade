package com.example.pocketarcade;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText nickname;
    private TextView record;
    private SharedPreferences prefs;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_main);
        nickname=findViewById(R.id.nicknameInput); record=findViewById(R.id.recordValue);
        prefs=getSharedPreferences("defesa_prefs",MODE_PRIVATE);
        String saved=prefs.getString("player_name",""); nickname.setText(saved);
        findViewById(R.id.startGame).setOnClickListener(v -> {
            String name=nickname.getText().toString().trim();
            if(name.isEmpty()){nickname.setError("Digite seu apelido");return;}
            prefs.edit().putString("player_name",name).apply();
            startActivity(new Intent(this,GameActivity.class).putExtra("player",name));
        });
        findViewById(R.id.openHistory).setOnClickListener(v -> startActivity(new Intent(this,HistoryActivity.class)));
    }
    @Override protected void onResume(){super.onResume(); if(record!=null)record.setText(String.valueOf(prefs.getInt("best_score",0)));}
}
