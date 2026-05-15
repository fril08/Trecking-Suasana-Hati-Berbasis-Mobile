package com.example.embun.util;

import android.os.Handler;
import android.os.Looper;

public final class ThreadUtils {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private ThreadUtils() {}

    public static void runOnMain(Runnable task) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN_HANDLER.post(task);
        }
    }
}
