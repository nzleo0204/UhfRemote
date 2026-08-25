package com.leo.uhf.rfid.service;

import com.leo.uhf.rfid.model.State;

/** 为与 Android 服务交互定义的读写器会话边界。 */
public interface ReaderService {
    void start();
    void stop();
    void update(State state);
}
