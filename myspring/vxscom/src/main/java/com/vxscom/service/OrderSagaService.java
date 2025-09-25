package com.vxscom.service;

import com.vxscom.dto.InventoryCheckRequest;
import com.vxscom.dto.OrderRequest;
import com.vxscom.dto.OrderResponse;
import com.vxscom.kafka.KafkaConstants;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderSagaService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ConcurrentHashMap<String, CompletableFuture<OrderResponse>> pendingOrders = new ConcurrentHashMap<>();

    public OrderSagaService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Step 1: The API call starts the process
    public CompletableFuture<OrderResponse> placeOrder(OrderRequest orderRequest) {
        String orderId = "order-" + System.currentTimeMillis(); // Simple unique ID
        System.out.println("Generated orderId: " + orderId);
        CompletableFuture<OrderResponse> future = new CompletableFuture<>();
        pendingOrders.put(orderId, future);

        InventoryCheckRequest inventoryCheckRequest = new InventoryCheckRequest();
        inventoryCheckRequest.setOrderId(orderId);
        inventoryCheckRequest.setProductId(orderRequest.getProductId());
        inventoryCheckRequest.setQuantity(orderRequest.getQuantity());

        // Step 2: Send the inventory check request to Kafka
        System.out.println("Sending inventory check request for orderId: " + orderId);
        kafkaTemplate.send(KafkaConstants.PRODUCT_INVENTORY_CHECK_TOPIC, inventoryCheckRequest);

        return future;
    }

    // Step 3: (NEW) The "Product Service" listener that was missing
    @KafkaListener(topics = KafkaConstants.PRODUCT_INVENTORY_CHECK_TOPIC, groupId = "vxscom-product-checker")
    public void handleInventoryCheck(InventoryCheckRequest request) {
        System.out.println("Received inventory check for orderId: " + request.getOrderId());
        OrderResponse response = new OrderResponse();
        response.setOrderId(request.getOrderId());

        // Simulate checking the inventory. For now, we'll just say it's available.
        response.setStatus("AVAILABLE");

        // Step 4: Send the status back to the order service
        System.out.println("Sending inventory status for orderId: " + request.getOrderId());
        kafkaTemplate.send(KafkaConstants.ORDER_INVENTORY_STATUS_TOPIC, response);
    }

    // Step 5: The original listener that completes the web request
    @KafkaListener(topics = KafkaConstants.ORDER_INVENTORY_STATUS_TOPIC, groupId = "vxscom-order")
    public void handleOrderStatus(OrderResponse orderResponse) {
        System.out.println("Received final order status for orderId: " + orderResponse.getOrderId());
        CompletableFuture<OrderResponse> future = pendingOrders.remove(orderResponse.getOrderId());
        if (future != null) {
            future.complete(orderResponse);
        }
    }

    public ConcurrentHashMap<String, CompletableFuture<OrderResponse>> getPendingOrders() {
        return pendingOrders;
    }
}
