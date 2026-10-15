package com.example.pocketarcade;

import android.util.Log;

final class ActivityLog {
    private ActivityLog() { }

    static void lifecycle(String screen, String event) {
        Log.d("PocketArcade/" + screen, event);
    }
}
