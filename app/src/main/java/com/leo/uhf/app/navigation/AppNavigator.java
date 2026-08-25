package com.leo.uhf.app.navigation;

import android.content.Context;
import androidx.annotation.NonNull;
import com.leo.uhf.demo.common.DemoNavigation;
import com.leo.uhf.demo.feedback.FeedbackActivity;
import com.leo.uhf.demo.order.OrderListActivity;
import com.leo.uhf.demo.shipment.ShipmentQueryActivity;

/** Application-owned destinations for independently packaged business features. */
public final class AppNavigator implements DemoNavigation.Navigator {
    @Override
    public void openOrders(@NonNull Context context) {
        OrderListActivity.start(context);
    }

    @Override
    public void openShipments(@NonNull Context context) {
        ShipmentQueryActivity.start(context);
    }

    @Override
    public void openFeedback(@NonNull Context context) {
        FeedbackActivity.start(context);
    }
}
