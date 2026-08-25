package com.leo.uhf.rfid.model;

/**
 * 定义面向用户展示的连接失败类别。
 */
public enum ConnectionFailure {
    NONE,
    BLUETOOTH,
    READER;

    public static ConnectionFailure from(ConnectionType transport, ConnectionPhase failedPhase) {
        return transport == ConnectionType.BLE
                && failedPhase != ConnectionPhase.VERIFYING_MODULE
                && failedPhase != ConnectionPhase.UPDATING_PARAMETERS
                ? BLUETOOTH : READER;
    }
}
