package com.example.pocketarcade;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameActivity extends AppCompatActivity {
    private final String[] directions={"ESQUERDA","CENTRO","DIREITA"};
    private TextView prompt,scoreText,timeText,feedback; private Button[] choices; private CountDownTimer timer,shotTimer;
    private int score=0,streak=0,seconds=30,target,cue,shots; private long started; private boolean finished=false;
    private String player; private final Random random=new Random();
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_game);
        player=getIntent().getStringExtra("player"); if(player==null)player="Goleiro";
        prompt=findViewById(R.id.shotPrompt); scoreText=findViewById(R.id.gameScore);timeText=findViewById(R.id.gameTime);feedback=findViewById(R.id.feedback);
        choices=new Button[]{findViewById(R.id.left),findViewById(R.id.center),findViewById(R.id.right)};
        for(int i=0;i<3;i++){final int n=i;choices[i].setOnClickListener(v->choose(n));}
        started=System.currentTimeMillis();nextShot();timer=new CountDownTimer(30000,1000){public void onTick(long m){seconds=(int)(m/1000);timeText.setText("00:"+String.format(java.util.Locale.getDefault(),"%02d",seconds));}public void onFinish(){seconds=0;finishGame();}}.start();
    }
    private void nextShot(){
        if(finished)return;
        shots++;
        target=random.nextInt(3);
        cue=target;
        int feintChance=Math.min(55,15+((shots-1)/4)*10);
        if(random.nextInt(100)<feintChance)cue=(target+1+random.nextInt(2))%3;
        long responseMs=Math.max(1000,2800-((shots-1)/4)*250L);
        if(shotTimer!=null)shotTimer.cancel();
        shotTimer=new CountDownTimer(responseMs,200){
            public void onTick(long millis){prompt.setText("PISTA: o corpo aponta para "+directions[cue]+"\nSalte em "+String.format(java.util.Locale.getDefault(),"%.1f s",millis/1000f));}
            public void onFinish(){if(finished)return;miss(true);nextShot();}
        }.start();
    }
    private void choose(int n){
        if(finished)return;
        if(shotTimer!=null)shotTimer.cancel();
        if(n==target){streak++;int gained=10+(streak>=3?5:0);score+=gained;feedback.setText(streak>=3?"DEFESAÇA! +"+gained+" • sequência "+streak:"DEFESA! +"+gained);feedback.setTextColor(getColor(R.color.success));}
        else miss(false);
        scoreText.setText(String.valueOf(score));
        choices[n].animate().scaleX(.9f).scaleY(.9f).setDuration(90).withEndAction(()->choices[n].animate().scaleX(1).scaleY(1).setDuration(90).start()).start();
        nextShot();
    }
    private void miss(boolean timeout){
        int penalty=Math.min(16,8+((shots-1)/4)*2);
        score=Math.max(0,score-penalty);streak=0;
        feedback.setText(timeout?"GOL! Tempo esgotado • -"+penalty+" pts":"GOL! -"+penalty+" pts • foi para "+directions[target]);
        feedback.setTextColor(getColor(R.color.pink));scoreText.setText(String.valueOf(score));
    }
    private void finishGame(){if(finished)return;finished=true;if(timer!=null)timer.cancel();if(shotTimer!=null)shotTimer.cancel();for(Button b:choices)b.setEnabled(false);
        int duration=(int)((System.currentTimeMillis()-started)/1000);android.content.SharedPreferences p=getSharedPreferences("defesa_prefs",MODE_PRIVATE);int old=p.getInt("best_score",0);boolean record=score>old;if(record)p.edit().putInt("best_score",score).apply();
        ExecutorService ex=Executors.newSingleThreadExecutor();ex.execute(()->{
            try{
                MatchApi.post(player,score,duration,record);
                runOnUiThread(()->Toast.makeText(getApplicationContext(),"Partida registrada no histórico.",Toast.LENGTH_LONG).show());
            }catch(Exception e){
                android.util.Log.w("MatchApi","Não foi possível registrar a partida no WebService",e);
                runOnUiThread(()->Toast.makeText(getApplicationContext(),"Falha ao registrar no histórico. Confira se o servidor está ativo.",Toast.LENGTH_LONG).show());
            }finally{ex.shutdown();}
        });
        new AlertDialog.Builder(this).setTitle("Fim de jogo!").setMessage("Placar final: "+score+" pontos\n"+(record?"🏆 Novo recorde pessoal!":"Recorde: "+Math.max(old,score))+"\nEnviando resultado ao histórico...")
            .setCancelable(false).setPositiveButton("Jogar novamente",(d,w)->recreate()).setNegativeButton("Tela inicial",(d,w)->finish()).show();
    }
    @Override public void onBackPressed(){if(!finished)new AlertDialog.Builder(this).setTitle("Encerrar partida?").setMessage("Seu placar atual não será enviado ao histórico.").setNegativeButton("Continuar",null).setPositiveButton("Sair",(d,w)->{if(timer!=null)timer.cancel();if(shotTimer!=null)shotTimer.cancel();finish();}).show();else super.onBackPressed();}
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();if(shotTimer!=null)shotTimer.cancel();super.onDestroy();}
}
