package com.leo.uhf.demo.common.data;

import com.leo.uhf.demo.auth.data.AuthRepository;
import com.leo.uhf.demo.feedback.data.FeedbackRepository;
import com.leo.uhf.demo.order.data.OrderRepository;
import com.leo.uhf.demo.shipment.data.ShipmentRepository;
import com.leo.uhf.demo.stock.data.StockRepository;

/** Repository contract supplied by the application composition root. */
public interface BusinessRepositoryProvider {
    AuthRepository auth();

    StockRepository stock();

    OrderRepository order();

    ShipmentRepository shipment();

    FeedbackRepository feedback();
}
