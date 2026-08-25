package com.leo.uhf.demo.feedback;

import android.text.TextUtils;
import com.leo.uhf.core.data.DataCallback;
import com.leo.uhf.core.data.mock.BaseMockRepository;

/** 反馈示例数据。Demo 用途，返回内存构造的 Mock 数据。 */
public final class FeedbackData {
    private static final MockResponder MOCK = new MockResponder();

    private FeedbackData() {}

    public static void submitFeedback(FeedbackDraft draft, DataCallback<Boolean> callback) {
        if (draft == null || TextUtils.isEmpty(draft.title) || TextUtils.isEmpty(draft.detail)) {
            MOCK.respondMock(callback, Boolean.FALSE, Boolean.FALSE);
            return;
        }
        MOCK.respondMock(callback, Boolean.TRUE, Boolean.TRUE);
    }

    private static final class MockResponder extends BaseMockRepository {
        <T> void respondMock(DataCallback<T> callback, T data, T emptyData) {
            super.respond(callback, data, emptyData);
        }
    }
}
