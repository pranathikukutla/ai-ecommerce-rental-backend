package com.ecommerce.service;

import com.ecommerce.dto.PaymentDto;
import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final LoyaltyService loyaltyService;

    public Map<String, Object> purchase(PaymentDto.PurchaseRequest req, User user) {
        double subtotal = 0;
        List<Order.OrderItem> orderItems = new ArrayList<>();

        for (PaymentDto.PurchaseRequest.PurchaseItem item : req.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product " + item.getProductId() + " not found."));
            if (!product.isActive() || !product.isAvailableForSale())
                throw new RuntimeException(product.getName() + " is not available for purchase.");
            if (product.isExclusive() && !user.isPremium())
                throw new RuntimeException(product.getName() + " is exclusive to Premium members.");
            if (product.getAvailableStock() < item.getQuantity())
                throw new RuntimeException("Insufficient stock for " + product.getName() + ".");

            double lineTotal = product.getPrice() * item.getQuantity();
            subtotal += lineTotal;

            Order.OrderItem oi = new Order.OrderItem();
            oi.setProductId(product.getId());
            oi.setQuantity(item.getQuantity());
            oi.setPriceAtPurchase(product.getPrice());
            oi.setSubtotal(lineTotal);
            orderItems.add(oi);
        }

        double tax = Math.round(subtotal * 0.08 * 100.0) / 100.0;
        double shippingFee = subtotal > 100 ? 0 : 9.99;
        double totalAmount = Math.round((subtotal + tax + shippingFee) * 100.0) / 100.0;

        // Process payment
        Map<String, Object> payResult = paymentService.processPayment(
                user.getId(), "purchase", totalAmount,
                "Purchase of " + req.getItems().size() + " item(s)",
                req.getMockCardNumber(), null, null
        );

        if (!(boolean) payResult.get("success")) {
            throw new RuntimeException((String) payResult.get("message"));
        }

        Payment payment = (Payment) payResult.get("payment");

        // Create order
        Order order = new Order();
        order.setUserId(user.getId());
        order.setOrderNumber(generateOrderNumber());
        order.setItems(orderItems);
        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setShippingFee(shippingFee);
        order.setTotalAmount(totalAmount);
        order.setStatus("confirmed");
        order.setPaymentId(payment.getId());

        if (req.getShippingAddress() != null) {
            Order.ShippingAddress sa = new Order.ShippingAddress();
            sa.setStreet(req.getShippingAddress().getStreet());
            sa.setCity(req.getShippingAddress().getCity());
            sa.setState(req.getShippingAddress().getState());
            sa.setCountry(req.getShippingAddress().getCountry());
            sa.setZip(req.getShippingAddress().getZip());
            order.setShippingAddress(sa);
        }

        Order saved = orderRepository.save(order);

        // Update payment with orderId
        payment.setOrderId(saved.getId());
        paymentRepository.save(payment);

        // Deduct stock
        for (PaymentDto.PurchaseRequest.PurchaseItem item : req.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(p -> {
                p.setStock(p.getStock() - item.getQuantity());
                p.setTotalSold(p.getTotalSold() + item.getQuantity());
                productRepository.save(p);
            });
        }

        // Award loyalty points
        Map<String, Object> loyalty = loyaltyService.awardPurchasePoints(user.getId(), totalAmount, saved.getId());

        return Map.of(
                "order", Map.of("orderNumber", saved.getOrderNumber(), "totalAmount", totalAmount, "status", saved.getStatus()),
                "payment", Map.of("transactionId", payment.getTransactionId(), "status", payment.getStatus()),
                "loyalty", Map.of("pointsAwarded", (int) totalAmount, "newBalance", loyalty.get("newBalance"))
        );
    }

    public Page<Order> getMyOrders(String userId, int page, int limit) {
        return orderRepository.findByUserId(userId, PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));
    }

    private String generateOrderNumber() {
        String ts = String.valueOf(System.currentTimeMillis()).substring(5);
        String rand = Integer.toString(new Random().nextInt(900) + 100);
        return "ORD-" + ts + "-" + rand;
    }
}
