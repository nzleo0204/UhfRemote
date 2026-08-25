package com.leo.uhf.rfid.core;

import com.leo.uhf.rfid.service.Dispatcher;
import com.leo.uhf.rfid.service.MainThreadDispatcher;
import com.leo.uhf.rfid.storage.MmkvConnectionStore;
import com.leo.uhf.rfid.storage.ConfigCache;
import com.leo.uhf.rfid.storage.ConfigStore;
import com.leo.uhf.rfid.storage.ConnectionStore;
import com.leo.uhf.rfid.transport.BleTransport;
import com.leo.uhf.rfid.transport.BleChannel;
import com.leo.uhf.rfid.transport.WifiMonitor;
import com.leo.uhf.rfid.transport.WifiNetworkMonitor;

import android.app.Application;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 集中保存 Reader 会话所需的可注入依赖，并提供生产环境装配入口。
 */
final class SessionDeps {
    /** 创建 SDK 串行执行器的工厂。 */
    final Supplier<ExecutorService> sdkExecutorFactory;
    /** 将状态通知切换到 Android 主线程的调度器。 */
    final Dispatcher mainThread;
    /** 创建 BLE 传输对象的工厂。 */
    final Function<BleChannel.Listener, BleChannel> bleTransportFactory;
    /** 创建 Wi-Fi 网络监视器的工厂。 */
    final Function<WifiMonitor.Listener, WifiMonitor> wifiMonitorFactory;
    final ConnectionStore connectionStore;
    final ConfigStore configurationStore;
    final Function<Progress, String> messageResolver;
    SessionDeps(Supplier<ExecutorService> sdkExecutorFactory,
            Dispatcher mainThread,
            Function<BleChannel.Listener, BleChannel> bleTransportFactory,
            Function<WifiMonitor.Listener, WifiMonitor> wifiMonitorFactory,
            ConnectionStore connectionStore,
            ConfigStore configurationStore,
            Function<Progress, String> messageResolver) {
        this.sdkExecutorFactory = sdkExecutorFactory;
        this.mainThread = mainThread;
        this.bleTransportFactory = bleTransportFactory;
        this.wifiMonitorFactory = wifiMonitorFactory;
        this.connectionStore = connectionStore;
        this.configurationStore = configurationStore;
        this.messageResolver = messageResolver;
    }

    static SessionDeps production(Application application,
            Function<Progress, String> messageResolver) {
        return new SessionDeps(SessionDeps::createSdkExecutor,
                new MainThreadDispatcher(), BleTransport::new,
                listener -> new WifiNetworkMonitor(application, listener),
                new MmkvConnectionStore(), new ConfigCache(), messageResolver);
    }

    private static ExecutorService createSdkExecutor() {
        return Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "uhf-sdk");
            thread.setDaemon(true);
            return thread;
        });
    }
}
