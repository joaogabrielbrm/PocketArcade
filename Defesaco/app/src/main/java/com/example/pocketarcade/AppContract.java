package com.example.pocketarcade;

import android.app.Activity;
import android.content.Intent;

final class AppContract {
    static final String EXTRA_PLAYER_NAME = "com.example.pocketarcade.PLAYER_NAME";
    static final String EXTRA_LAST_MODULE = "com.example.pocketarcade.LAST_MODULE";

    private AppContract() { }

    static void endSession(Activity activity, String lastModule) {
        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(EXTRA_LAST_MODULE, lastModule);
        activity.startActivity(intent);
    }
}
