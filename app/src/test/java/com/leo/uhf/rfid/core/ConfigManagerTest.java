package com.leo.uhf.rfid.core;

import com.leo.uhf.rfid.model.*;
import com.leo.uhf.rfid.storage.*;
import com.leo.uhf.rfid.bridge.*;
import com.leo.uhf.rfid.bridge.FakeSdkGateway;
import com.leo.uhf.rfid.core.Observer;
import com.leo.uhf.rfid.core.StatePublisher;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

/**
 * 验证读写器参数读取、更新和缓存行为。
 */
public final class ConfigManagerTest {
    private FakeSdkGateway gateway;
    private MemoryStore store;
    private RecordingObserver observer;
    private ConfigManager manager;

    @Before
    public void setUp() {
        gateway = new FakeSdkGateway();
        store = new MemoryStore();
        observer = new RecordingObserver();
        StatePublisher publisher = new StatePublisher(Runnable::run);
        publisher.addObserver(observer);
        manager = new ConfigManager(gateway, store, publisher);
        manager.restore(new Config(200, 1, 0, 0, 0, true, 7));
    }

    @Test
    public void setPower_updatesCacheAndPublishesSnapshot() {
        assertEquals(0, manager.setPower(ModuleSubtype.R2000, 275));

        assertEquals(275, gateway.lastPower);
        assertEquals(275, manager.getConfiguration().powerTenthsDbm);
        assertEquals(275, store.configuration.powerTenthsDbm);
        assertEquals(275, observer.configuration.powerTenthsDbm);
    }

    @Test
    public void failedBlfWrite_keepsPreviousConfiguration() {
        gateway.blfStatus = 9;

        assertEquals(9, manager.setBlf(ModuleSubtype.R2000, 2));

        assertEquals(0, manager.getConfiguration().blfProfile);
        assertEquals(0, observer.publishCount);
    }

    @Test
    public void unsupportedInventoryMode_fallsBackToHighPerformance() {
        manager.setInventoryMode(ModuleSubtype.RM8011, 2);

        assertEquals(1, manager.getInventoryMode());
        assertEquals(1, manager.getConfiguration().inventoryMode);
    }

    private static final class MemoryStore implements ConfigStore {
        private Config configuration;
        private int selected;

        @Override
        public void saveConfiguration(ModuleSubtype subtype, Config configuration) {
            this.configuration = configuration;
        }

        @Override
        public Config loadConfiguration(ModuleSubtype subtype) {
            return configuration;
        }

        @Override public void saveSelected(ModuleSubtype subtype, int selected) {
            this.selected = selected;
        }

        @Override public int loadSelected(ModuleSubtype subtype) { return selected; }
    }

    private static final class RecordingObserver implements Observer {
        private Config configuration;
        private int publishCount;

        @Override
        public void onReaderConfigurationChanged(Config configuration) {
            this.configuration = configuration;
            publishCount++;
        }
    }
}
