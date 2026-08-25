package com.leo.uhf.rfid.storage;

import com.leo.uhf.rfid.model.*;

/**
 * 定义读写器运行参数缓存的读写接口。
 */
public interface ConfigStore {
    void saveConfiguration(ModuleSubtype subtype, Config configuration);
    Config loadConfiguration(ModuleSubtype subtype);
    void saveSelected(ModuleSubtype subtype, int selected);
    int loadSelected(ModuleSubtype subtype);
}
