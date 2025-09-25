package com.psy.base;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 招标采购的明细参数
 */
@Data
public class PurchaseItems {
    //品目分类编码
    String itemId;
    //名称
    String name;
    //规格参数
    String param;

    //参数1：{货物：品牌,工程：施工范围,服务：服务范围}
    String a;
    //参数3：{货物：型号,工程：施工工期,服务：服务要求}
    String b;
    //参数3：{货物：规格参数,工程：项目经理,服务：服务期限}
    String c;

    //计量单位
    String unit;

    //数量
    BigDecimal quantity;
    //单价
    BigDecimal price;

    //小计
    BigDecimal amount;

    //合计
    public BigDecimal getAmount() {
        return amount!=null?amount:(null == quantity || null == price) ? BigDecimal.ZERO : quantity.multiply(price).setScale(2, BigDecimal.ROUND_FLOOR);
    }
}
