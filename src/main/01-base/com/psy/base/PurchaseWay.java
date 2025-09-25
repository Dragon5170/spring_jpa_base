package com.psy.base;

import java.util.Arrays;

//采购方式
public enum PurchaseWay {
    公开招标(10),竞争性磋商(11),竞争性谈判(12),询价(1),竞价(2),其他(3);
    public Integer way;

    PurchaseWay(int i) {
        this.way = i;
    }


    public static String getTips(int way) {
        return Arrays.stream(PurchaseWay.values())
                .filter(s -> s.way.equals(way))
                .findFirst()
                .map(s -> s.name())
                .orElse("未知");
    }
}