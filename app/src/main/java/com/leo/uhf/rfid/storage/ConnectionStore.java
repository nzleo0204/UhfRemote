package com.leo.uhf.rfid.storage;

import com.leo.uhf.rfid.model.*;

/**
 * 定义读写器连接信息的持久化接口。
 */
public interface ConnectionStore {
    String getWifiAddress();
    void saveWifiAddress(String address);
}
