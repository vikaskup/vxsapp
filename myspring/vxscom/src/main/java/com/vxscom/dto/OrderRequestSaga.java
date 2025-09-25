package com.vxscom.dto;

import lombok.Data;

@Data
public class OrderRequestSaga {
    private String orderId;
    private Long productId;
    private Integer quantity;
}
