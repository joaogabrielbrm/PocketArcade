package com.example.pocketarcade;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/** REST client for the companion server in backend/server.js. */
public final class MatchApi {
    // Android emulator's host-loopback. Change to your computer's LAN IP on a physical device.
    public static final String BASE_URL="http://10.0.2.2:3000/api/matches";
    private MatchApi(){}
    public static void post(String player,int score,int duration,boolean record) throws Exception {
        JSONObject body=new JSONObject(); body.put("player",player); body.put("date",java.time.Instant.now().toString());
        body.put("score",score); body.put("durationSeconds",duration); body.put("newRecord",record);
        HttpURLConnection c=(HttpURLConnection)new URL(BASE_URL).openConnection(); c.setRequestMethod("POST"); c.setConnectTimeout(5000);c.setReadTimeout(5000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");
        try(OutputStream o=c.getOutputStream()){o.write(body.toString().getBytes(StandardCharsets.UTF_8));}
        int status=c.getResponseCode(); c.disconnect(); if(status<200||status>=300)throw new IOException("HTTP "+status);
    }
    public static JSONArray get() throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(BASE_URL).openConnection();c.setRequestMethod("GET");c.setConnectTimeout(5000);c.setReadTimeout(5000);
        int status=c.getResponseCode();if(status<200||status>=300){c.disconnect();throw new IOException("HTTP "+status);}
        StringBuilder b=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null)b.append(line);}finally{c.disconnect();}
        return new JSONArray(b.toString());
    }
}
