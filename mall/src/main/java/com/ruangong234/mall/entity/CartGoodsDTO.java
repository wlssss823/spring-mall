package com.ruangong234.mall.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 购物车+商品信息DTO
 */
@Data
public class CartGoodsDTO {
    private Long id;

    private Long adminUserId;

    private Long goodsId;

    private Integer goodsNum;

    private BigDecimal goodsPrice;

    private Integer isDeleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;
    private String goodsName;
    private String goodsCoverImg;
}