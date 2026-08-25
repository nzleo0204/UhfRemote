package com.leo.uhf.demo.auth;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.leo.uhf.demo.common.DataCallback;
import java.util.Random;

/** 认证示例数据。Demo 用途，返回内存构造的 Mock 数据。 */
public final class AuthData {
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final Random RANDOM = new Random();

    private AuthData() {}

    public static void login(String username, String password, DataCallback<UserInfo> callback) {
        int delay = 300 + RANDOM.nextInt(501);
        HANDLER.postDelayed(() -> {
            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                callback.onFail(new IllegalArgumentException("请输入用户名和密码"));
                return;
            }
            callback.onSuccess(new UserInfo(username, "管理员", true));
        }, delay);
    }
}
