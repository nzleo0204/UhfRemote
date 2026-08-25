package com.leo.uhf.rfid.config;

/** Owns the BLE, Wi-Fi, serial and connection-state section of the reader configuration. */
public final class ConnectionFragment extends ConfigSectionFragment {
    public static ConnectionFragment newInstance() {
        return new ConnectionFragment();
    }
}
