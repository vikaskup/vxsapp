package com.vxscom.dto;

import lombok.Data;

@Data
public class InventoryCheckRequest {
    private String orderId;
    private Long productId;
    private Integer quantity;
}
