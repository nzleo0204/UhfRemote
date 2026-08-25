package com.leo.uhf.app.bootstrap;

import android.app.Application;
import androidx.annotation.NonNull;
import cn.wandersnail.ble.EasyBLE;
import cn.wandersnail.ble.ScanConfiguration;
import cn.wandersnail.ble.ScannerType;
import cn.wandersnail.commons.poster.ThreadMode;
import com.hjq.core.manager.ActivityManager;
import com.hjq.toast.Toaster;
import com.leo.uhf.R;
import com.leo.uhf.app.crash.CrashHandler;
import com.leo.uhf.app.navigation.AppNavigator;
import com.leo.uhf.demo.common.DemoNavigation;
import com.leo.uhf.core.util.AppConfig;
import com.leo.uhf.rfid.core.Session;
import com.leo.uhf.rfid.core.Progress;
import com.leo.uhf.rfid.service.NotificationConfig;
import com.leo.uhf.app.MainActivity;
import com.tencent.bugly.library.Bugly;
import com.tencent.bugly.library.BuglyBuilder;
import com.tencent.mmkv.MMKV;

/** 负责应用依赖装配和第三方 SDK 初始化。 */
public final class AppInitializer {
    private AppInitializer() {}

    public static void initializeApplication(@NonNull Application application) {
        MMKV.initialize(application);
        DemoNavigation.initialize(new AppNavigator());

        ScanConfiguration scanConfiguration = new ScanConfiguration()
                .setScannerType(ScannerType.LE)
                .setScanPeriodMillis(15_000)
                .setOnlyAcceptBleDevice(true)
                .setAcceptSysConnectedDevice(true);
        EasyBLE easyBle = EasyBLE.getBuilder()
                .setScanConfiguration(scanConfiguration)
                .setMethodDefaultThreadMode(ThreadMode.BACKGROUND)
                .build();
        easyBle.setLogEnabled(AppConfig.isDebug());
        easyBle.initialize(application);
        Toaster.init(application);
        Toaster.setDebugMode(AppConfig.isDebug());
        CrashHandler.register(application);

        BuglyBuilder builder = new BuglyBuilder(AppConfig.getBuglyId(), AppConfig.getBuglyKey());
        builder.debugMode = AppConfig.isDebug();
        Bugly.init(application, builder);
        ActivityManager.getInstance().init(application);
    }

    public static void initializeReader(@NonNull Application application) {
        Session.initialize(application, progress -> application.getString(
                readerProgressText(progress)), new NotificationConfig(
                R.mipmap.launcher_ic,
                application.getString(R.string.reader_service_channel_name),
                application.getString(R.string.reader_service_connected),
                application.getString(R.string.reader_service_connecting),
                application.getString(R.string.reader_service_disconnected),
                application.getString(R.string.reader_service_action_disconnect),
                new android.content.Intent(application, MainActivity.class)));
    }

    private static int readerProgressText(Progress progress) {
        return switch (progress) {
            case VERIFYING_MODULE -> R.string.reader_verifying_detail;
            case UPDATING_PARAMETERS -> R.string.handshake_updating_params;
            case READING_POWER -> R.string.handshake_reading_power;
            case READING_PROTOCOL -> R.string.handshake_reading_protocol;
            case READING_SESSION -> R.string.handshake_reading_session;
            case READING_BLF -> R.string.handshake_reading_blf;
        };
    }
}
