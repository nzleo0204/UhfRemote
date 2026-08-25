package com.leo.uhf.rfid.core;

import com.leo.uhf.rfid.model.*;
import com.leo.uhf.rfid.core.Observer;
import com.leo.uhf.rfid.storage.*;
import com.leo.uhf.rfid.bridge.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.Collections;
import java.util.List;
import org.junit.Test;

/**
 * 验证连接状态发布器的观察者通知和生命周期行为。
 */
public final class StatePublisherTest {

    @Test
    public void addObserver_dispatchesInitialStateAndCanRemoveObserver() {
        StatePublisher publisher = new StatePublisher(Runnable::run);
        RecordingObserver observer = new RecordingObserver();

        publisher.addObserver(observer, () -> observer.initialDispatchCount++);

        assertEquals(1, observer.initialDispatchCount);
        assertEquals(1, publisher.getObserverCount());

        publisher.removeObserver(observer);
        publisher.publishState(State.disconnected());

        assertEquals(0, publisher.getObserverCount());
        assertNull(observer.state);
    }

    @Test
    public void publishMethods_forwardEveryReaderEvent() {
        StatePublisher publisher = new StatePublisher(Runnable::run);
        RecordingObserver observer = new RecordingObserver();
        State state = new State.Builder().phase(ConnectionPhase.CONNECTED).build();
        Config configuration = new Config(300, 1, 0, 0, 0, false, 4);
        Tag tag = new Tag("EPC", "DATA", -45, 0, 1);
        InventoryItem item = new InventoryItem("EPC", "DATA", -45, 2, "chip");
        InventoryMaskConfig mask = new InventoryMaskConfig(1, 32, 8, new byte[] {0x01});

        publisher.addObserver(observer);
        publisher.publishState(state);
        publisher.publishConfiguration(configuration);
        publisher.publishCurrentTag(tag);
        publisher.publishInventoryUpdate(Collections.singletonList(item), 2);
        publisher.publishMask(mask);
        publisher.publishSingleTagMask(mask);
        publisher.notifyUnexpectedDisconnect(DisconnectReason.WIFI_LOST);

        assertSame(state, observer.state);
        assertSame(configuration, observer.configuration);
        assertSame(tag, observer.tag);
        assertSame(item, observer.items.get(0));
        assertEquals(2, observer.totalReads);
        assertSame(mask, observer.inventoryMask);
        assertSame(mask, observer.singleTagMask);
        assertEquals(DisconnectReason.WIFI_LOST, observer.disconnectReason);
    }

    private static final class RecordingObserver implements Observer {
        private int initialDispatchCount;
        private State state;
        private Config configuration;
        private Tag tag;
        private List<InventoryItem> items;
        private long totalReads;
        private InventoryMaskConfig inventoryMask;
        private InventoryMaskConfig singleTagMask;
        private DisconnectReason disconnectReason;

        @Override
        public void onReaderStateChanged(State state) { this.state = state; }

        @Override
        public void onReaderConfigurationChanged(Config configuration) {
            this.configuration = configuration;
        }

        @Override
        public void onCurrentTagChanged(Tag tag) { this.tag = tag; }

        @Override
        public void onInventoryChanged(List<InventoryItem> items, long totalReads) {
            this.items = items;
            this.totalReads = totalReads;
        }

        @Override
        public void onInventoryMaskChanged(InventoryMaskConfig config) {
            inventoryMask = config;
        }

        @Override
        public void onSingleTagMaskChanged(InventoryMaskConfig config) {
            singleTagMask = config;
        }

        @Override
        public void onReaderUnexpectedDisconnect(DisconnectReason reason) {
            disconnectReason = reason;
        }
    }
}
