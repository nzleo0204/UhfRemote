package com.leo.uhf.rfid.service;

import android.app.Application;
import android.content.Intent;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.leo.uhf.rfid.model.State;
import com.leo.uhf.rfid.service.ReaderService;

/**
 * 管理 Android 前台连接服务的生命周期和状态转发。
 */
public final class ServiceController implements ReaderService {
    private static final String TAG = "UhfReader";

    private final Application application;
    private final Object lock = new Object();
    private volatile ConnectionService service;
    private volatile State state = State.disconnected();

    public ServiceController(Application application) {
        this.application = application;
    }

    @Override
    public void start() {
        try {
            Intent intent = new Intent(application, ConnectionService.class)
                    .setAction(ConnectionService.ACTION_START);
            ContextCompat.startForegroundService(application, intent);
        } catch (Throwable error) {
            Log.e(TAG, "Unable to start reader connection service", error);
        }
    }

    @Override
    public void stop() {
        application.stopService(new Intent(application, ConnectionService.class));
    }

    @Override
    public void update(State updated) {
        state = updated;
        ConnectionService current = service;
        if (current != null) { current.updateReaderState(updated); }
    }

    public void onServiceCreated(ConnectionService created) {
        synchronized (lock) {
            service = created;
        }
        created.updateReaderState(state);
        Log.i(TAG, "reader connection foreground service created");
    }

    public void onServiceDestroyed(ConnectionService destroyed) {
        synchronized (lock) {
            if (service == destroyed) { service = null; }
        }
        Log.i(TAG, "reader connection foreground service destroyed");
    }
}
