package com.psy.base;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum StatusEnum {
    已删除(-9), 停用(-1), 待审(0), 正常(1);

    public Integer status;

    StatusEnum(Integer status) {
        this.status = status;
    }

    public static List<Integer> getAllStatus() {
        return Arrays.stream(values())
                .map(v -> v.status)
                .collect(Collectors.toList());
    }

    public static List<Integer> getReviewStatus() {
        return Arrays.stream(values())
                .map(v -> v.status)
                .collect(Collectors.toList());
    }

    public static String getTips(Integer status) {
        return Arrays.stream(values()).filter(v -> v.status.equals(status)).map(v -> v.name()).findFirst().orElse("未知");
    }

    public static List getList() {
        return Arrays.stream(values()).map(t -> new HashFMap<>().p("key", t.status).p("val", t.name())).collect(Collectors.toList());
    }
}