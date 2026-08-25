package com.leo.uhf.rfid.common;

import com.leo.uhf.core.base.BaseFragment;
import com.leo.uhf.rfid.common.RfidActivity;

/** 需要读写器处于可操作状态的 RFID 页面基类。 */
public abstract class RfidFragment extends BaseFragment<RfidActivity> {
    protected final boolean requireReaderOnline() {
        RfidActivity activity = getAttachActivity();
        return activity != null && activity.requireReaderOnline();
    }
}
