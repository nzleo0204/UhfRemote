package com.leo.uhf.app.composition;

import com.leo.uhf.demo.auth.data.AuthRepository;
import com.leo.uhf.demo.auth.data.mock.MockAuthRepository;
import com.leo.uhf.demo.common.data.BusinessRepositoryProvider;
import com.leo.uhf.demo.feedback.data.FeedbackRepository;
import com.leo.uhf.demo.feedback.data.mock.MockFeedbackRepository;
import com.leo.uhf.demo.order.data.OrderRepository;
import com.leo.uhf.demo.order.data.mock.MockOrderRepository;
import com.leo.uhf.demo.shipment.data.ShipmentRepository;
import com.leo.uhf.demo.shipment.data.mock.MockShipmentRepository;
import com.leo.uhf.demo.stock.data.StockRepository;
import com.leo.uhf.demo.stock.data.mock.MockStockRepository;

/** Production composition of the business repositories used by this application. */
public final class RepositoryProvider implements BusinessRepositoryProvider {
    private final AuthRepository auth = new MockAuthRepository();
    private final StockRepository stock = new MockStockRepository();
    private final OrderRepository order = new MockOrderRepository();
    private final ShipmentRepository shipment = new MockShipmentRepository();
    private final FeedbackRepository feedback = new MockFeedbackRepository();

    @Override
    public AuthRepository auth() {
        return auth;
    }

    @Override
    public StockRepository stock() {
        return stock;
    }

    @Override
    public OrderRepository order() {
        return order;
    }

    @Override
    public ShipmentRepository shipment() {
        return shipment;
    }

    @Override
    public FeedbackRepository feedback() {
        return feedback;
    }
}
