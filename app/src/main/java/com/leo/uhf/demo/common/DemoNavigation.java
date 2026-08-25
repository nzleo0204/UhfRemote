package com.leo.uhf.demo.common;

import android.content.Context;
import androidx.annotation.NonNull;

/** Demo 页面使用的应用导航入口。 */
public final class DemoNavigation {
    private static volatile Navigator navigator;

    private DemoNavigation() {}

    public static void initialize(@NonNull Navigator appNavigator) {
        navigator = appNavigator;
    }

    @NonNull
    public static Navigator get() {
        Navigator current = navigator;
        if (current == null) {
            throw new IllegalStateException("Demo navigation is not initialized");
        }
        return current;
    }

    public interface Navigator {
        void openOrders(@NonNull Context context);

        void openShipments(@NonNull Context context);

        void openFeedback(@NonNull Context context);
    }
}
