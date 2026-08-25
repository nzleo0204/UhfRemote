package com.leo.uhf.rfid.core;

import com.leo.uhf.rfid.model.*;
import com.leo.uhf.rfid.storage.*;
import com.leo.uhf.rfid.bridge.*;
import com.leo.uhf.rfid.transport.*;
import com.leo.uhf.rfid.core.Observer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;

/**
 * 验证连接管理器的连接、切换和断开行为。
 */
public final class ConnectionStateTest {
    private RecordingObserver observer;
    private List<State> consumedStates;
    private ConnectionState manager;

    @Before
    public void setUp() {
        observer = new RecordingObserver();
        consumedStates = new ArrayList<>();
        StatePublisher publisher = new StatePublisher(Runnable::run);
        publisher.addObserver(observer);
        manager = new ConnectionState(publisher, consumedStates::add);
    }

    @Test
    public void newAttempt_invalidatesOlderAsyncResults() {
        long first = manager.beginAttempt();
        long second = manager.beginAttempt();

        assertFalse(manager.isCurrent(first));
        assertTrue(manager.isCurrent(second));
        assertEquals(second, manager.getGeneration());
    }

    @Test
    public void connectSerial_delegatesToSessionOrchestrator() {
        AtomicReference<SerialConfig> receivedConfig = new AtomicReference<>();
        AtomicReference<SerialPowerController> receivedPower = new AtomicReference<>();
        manager.setSerialConnector((config, power) -> {
            receivedConfig.set(config);
            receivedPower.set(power);
        });
        SerialConfig config = new SerialConfig("/dev/ttyS1", 115200,
                ModuleSubtype.R2000, 0);
        SerialPowerController power = new DelayPowerController(0);

        manager.connectSerial(config, power);

        assertSame(config, receivedConfig.get());
        assertSame(power, receivedPower.get());
    }

    @Test
    public void publish_updatesStateServiceConsumerAndObservers() {
        State connected = new State.Builder()
                .phase(ConnectionPhase.CONNECTED).build();

        manager.publish(connected);

        assertSame(connected, manager.getState());
        assertSame(connected, consumedStates.get(0));
        assertSame(connected, observer.state);
    }

    @Test
    public void staleAttempt_cannotPublishProgressOrFailure() {
        long stale = manager.beginAttempt();
        long current = manager.beginAttempt();
        State staleFailure = new State.Builder()
                .phase(ConnectionPhase.FAILED).build();
        State currentProgress = new State.Builder()
                .phase(ConnectionPhase.VERIFYING_MODULE).build();

        assertFalse(manager.publishIfCurrent(stale, staleFailure));
        assertTrue(manager.publishIfCurrent(current, currentProgress));
        assertSame(currentProgress, manager.getState());
        assertEquals(1, consumedStates.size());
    }

    @Test
    public void unexpectedDisconnect_setsAlertUntilAcknowledged() {
        State disconnected = new State.Builder()
                .phase(ConnectionPhase.DISCONNECTED)
                .disconnectReason(DisconnectReason.LINK_LOST).build();

        manager.publishUnexpectedDisconnect(disconnected, DisconnectReason.LINK_LOST);

        assertTrue(manager.isPendingDisconnectAlert());
        assertEquals(DisconnectReason.LINK_LOST, manager.getLastUnexpectedReason());
        assertEquals(DisconnectReason.LINK_LOST, observer.reason);

        manager.acknowledgeDisconnect();
        assertFalse(manager.isPendingDisconnectAlert());
    }

    @Test
    public void acknowledgedConnectionFailure_isNotReplayedForTheSameState() {
        manager.beginAttempt();
        State failure = new State.Builder()
                .phase(ConnectionPhase.FAILED).build();
        manager.publish(failure);

        assertFalse(manager.isConnectionFailureAcknowledged(failure));

        manager.acknowledgeConnectionFailure(failure);

        assertTrue(manager.isConnectionFailureAcknowledged(failure));
    }

    @Test
    public void newConnectionFailure_isNotAcknowledgedByAnOlderDismissal() {
        manager.beginAttempt();
        State firstFailure = new State.Builder()
                .phase(ConnectionPhase.FAILED).build();
        manager.publish(firstFailure);
        manager.acknowledgeConnectionFailure(firstFailure);

        manager.beginAttempt();
        State secondFailure = new State.Builder()
                .phase(ConnectionPhase.FAILED).build();
        manager.publish(secondFailure);

        assertFalse(manager.isConnectionFailureAcknowledged(secondFailure));
    }

    private static final class RecordingObserver implements Observer {
        private State state;
        private DisconnectReason reason;
        @Override public void onReaderStateChanged(State state) { this.state = state; }
        @Override public void onReaderUnexpectedDisconnect(DisconnectReason reason) {
            this.reason = reason;
        }
    }
}
