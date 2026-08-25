package com.leo.uhf.demo.common.data;

import androidx.annotation.NonNull;
import com.leo.uhf.demo.auth.data.AuthRepository;
import com.leo.uhf.demo.feedback.data.FeedbackRepository;
import com.leo.uhf.demo.order.data.OrderRepository;
import com.leo.uhf.demo.shipment.data.ShipmentRepository;
import com.leo.uhf.demo.stock.data.StockRepository;

/** Business-facing repository access without depending on the application package. */
public final class BusinessRepositories {
    private static volatile BusinessRepositoryProvider provider;

    private BusinessRepositories() {}

    public static void initialize(@NonNull BusinessRepositoryProvider repositoryProvider) {
        provider = repositoryProvider;
    }

    public static AuthRepository auth() {
        return requireProvider().auth();
    }

    public static StockRepository stock() {
        return requireProvider().stock();
    }

    public static OrderRepository order() {
        return requireProvider().order();
    }

    public static ShipmentRepository shipment() {
        return requireProvider().shipment();
    }

    public static FeedbackRepository feedback() {
        return requireProvider().feedback();
    }

    private static BusinessRepositoryProvider requireProvider() {
        BusinessRepositoryProvider current = provider;
        if (current == null) {
            throw new IllegalStateException("Business repositories are not initialized");
        }
        return current;
    }
}
