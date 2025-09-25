package com.vxscom.dto;

import lombok.Data;

@Data
public class OrderResponse {
    private String orderId; // Changed from Long to String to match the rest of the flow
    private String status;
}
