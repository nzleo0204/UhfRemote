package com.leo.uhf.rfid.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * 验证连接失败原因到用户可见文案的转换。
 */
public final class ConnectionFailureTest {
    @Test
    public void bleTransportPhasesReportBluetoothFailure() {
        assertEquals(ConnectionFailure.BLUETOOTH,
                ConnectionFailure.from(ConnectionType.BLE, ConnectionPhase.CONNECTING));
        assertEquals(ConnectionFailure.BLUETOOTH,
                ConnectionFailure.from(ConnectionType.BLE,
                        ConnectionPhase.ENABLING_NOTIFICATIONS));
    }

    @Test
    public void handshakeAndWifiPhasesReportReaderFailure() {
        assertEquals(ConnectionFailure.READER,
                ConnectionFailure.from(ConnectionType.BLE,
                        ConnectionPhase.VERIFYING_MODULE));
        assertEquals(ConnectionFailure.READER,
                ConnectionFailure.from(ConnectionType.BLE,
                        ConnectionPhase.UPDATING_PARAMETERS));
        assertEquals(ConnectionFailure.READER,
                ConnectionFailure.from(ConnectionType.WIFI, ConnectionPhase.CONNECTING));
        assertEquals(ConnectionFailure.READER,
                ConnectionFailure.from(ConnectionType.SERIAL, ConnectionPhase.CONNECTING));
    }
}
