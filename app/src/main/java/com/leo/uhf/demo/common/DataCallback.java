package com.leo.uhf.demo.common;

import android.os.Handler;
import android.os.Looper;
import java.util.Random;

/**
 * 定义异步数据请求的成功与失败回调。
 */
public interface DataCallback<T> {
    void onSuccess(T data);

    void onFail(Exception e);

    static <T> void respondMock(DataCallback<T> callback, T data, T emptyData) {
        int delay = 300 + new Random().nextInt(501);
        new Handler(Looper.getMainLooper()).postDelayed(
                () -> callback.onSuccess(data), delay);
    }
}
