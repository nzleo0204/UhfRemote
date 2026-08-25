package com.leo.uhf.demo.feedback;

import android.text.TextUtils;
import com.leo.uhf.demo.common.DataCallback;

/** 反馈示例数据。Demo 用途，返回内存构造的 Mock 数据。 */
public final class FeedbackData {
    private FeedbackData() {}

    public static void submitFeedback(FeedbackDraft draft, DataCallback<Boolean> callback) {
        if (draft == null || TextUtils.isEmpty(draft.title) || TextUtils.isEmpty(draft.detail)) {
            DataCallback.respondMock(callback, Boolean.FALSE, Boolean.FALSE);
            return;
        }
        DataCallback.respondMock(callback, Boolean.TRUE, Boolean.TRUE);
    }
}
