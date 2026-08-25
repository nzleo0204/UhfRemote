package com.leo.uhf.rfid.bridge;

import com.leo.uhf.rfid.model.*;

/**
 * 定义读写器参数读取与设置的底层能力。
 */
public interface ConfigurationBridge {
    Config readConfiguration(ModuleSubtype subtype) throws ReaderException;
    int setProtocol(TagProtocol protocol);
    int setPowerTenthsDbm(int powerTenthsDbm);
    int setBlfProfile(int profile);
    int setSession(ModuleSubtype subtype, int session, int target, int selected);
    int setInventoryArea(int area, int address, int wordLen);
    int[] getInventoryArea();
    Integer getPowerTenthsDbm();
    Integer getBlfProfile();
    int[] getQueryValues(ModuleSubtype subtype);
    QParams getQParams(ModuleSubtype subtype);
}
