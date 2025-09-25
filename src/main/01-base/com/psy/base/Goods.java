package com.psy.base;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 上传商品明细
 */
@Data
public class Goods {

    String id;

    //采购目录编号
    String categoryNo;

    //名称(目录名称)
    String name;

    //品牌
    String brand;
    //型号
    String model;

    //规格参数
    String specification;
    //数量
    BigDecimal quantity;
    //金额
    BigDecimal amount;
    //单价
    BigDecimal price;


    //计量单位
    String unit;



}