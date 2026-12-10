package com.example.pocketarcade;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameActivity extends AppCompatActivity {
    private final String[] directions={"ESQUERDA","CENTRO","DIREITA"};
    private TextView prompt,scoreText,timeText,feedback; private Button[] choices; private CountDownTimer timer;
    private int score=0,streak=0,seconds=30,target; private long started; private boolean finished=false;
    private String player; private final Random random=new Random();
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_game);
        player=getIntent().getStringExtra("player"); if(player==null)player="Goleiro";
        prompt=findViewById(R.id.shotPrompt); scoreText=findViewById(R.id.gameScore);timeText=findViewById(R.id.gameTime);feedback=findViewById(R.id.feedback);
        choices=new Button[]{findViewById(R.id.left),findViewById(R.id.center),findViewById(R.id.right)};
        for(int i=0;i<3;i++){final int n=i;choices[i].setOnClickListener(v->choose(n));}
        started=System.currentTimeMillis();nextShot();timer=new CountDownTimer(30000,1000){public void onTick(long m){seconds=(int)(m/1000);timeText.setText("00:"+String.format(java.util.Locale.getDefault(),"%02d",seconds));}public void onFinish(){seconds=0;finishGame();}}.start();
    }
    private void nextShot(){target=random.nextInt(3);prompt.setText("CHUTE A CAMINHO!\nDefenda "+directions[target]+"!");}
    private void choose(int n){if(finished)return;if(n==target){streak++;int gained=10+(streak>=3?5:0);score+=gained;feedback.setText(streak>=3?"DEFESAÇA! +"+gained+" • sequência "+streak:"DEFESA! +"+gained);feedback.setTextColor(getColor(R.color.success));}else{streak=0;feedback.setText("GOL! O chute foi para "+directions[target]+". Próximo!");feedback.setTextColor(getColor(R.color.pink));}
        scoreText.setText(""+score);choices[n].animate().scaleX(.9f).scaleY(.9f).setDuration(90).withEndAction(()->choices[n].animate().scaleX(1).scaleY(1).setDuration(90).start()).start();nextShot();}
    private void finishGame(){if(finished)return;finished=true;if(timer!=null)timer.cancel();for(Button b:choices)b.setEnabled(false);
        int duration=(int)((System.currentTimeMillis()-started)/1000);android.content.SharedPreferences p=getSharedPreferences("defesa_prefs",MODE_PRIVATE);int old=p.getInt("best_score",0);boolean record=score>old;if(record)p.edit().putInt("best_score",score).apply();
        ExecutorService ex=Executors.newSingleThreadExecutor();ex.execute(()->{try{MatchApi.post(player,score,duration,record);}catch(Exception e){android.util.Log.w("MatchApi","Partida mantida localmente; POST indisponível",e);}finally{ex.shutdown();}});
        new AlertDialog.Builder(this).setTitle("Fim de jogo!").setMessage("Placar final: "+score+" pontos\n"+(record?"🏆 Novo recorde pessoal!":"Recorde: "+Math.max(old,score))+"\n"+(record?"Partida enviada ao histórico quando houver conexão.":"Resultado enviado ao histórico quando houver conexão."))
            .setCancelable(false).setPositiveButton("Jogar novamente",(d,w)->recreate()).setNegativeButton("Tela inicial",(d,w)->finish()).show();
    }
    @Override public void onBackPressed(){if(!finished)new AlertDialog.Builder(this).setTitle("Encerrar partida?").setMessage("Seu placar atual não será enviado ao histórico.").setNegativeButton("Continuar",null).setPositiveButton("Sair",(d,w)->{if(timer!=null)timer.cancel();finish();}).show();else super.onBackPressed();}
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();super.onDestroy();}
}
