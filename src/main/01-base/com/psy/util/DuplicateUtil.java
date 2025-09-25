package com.psy.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 操作去重工具类
 *
 *  1.根据对象的key进行是否重复的判断
 */
public class DuplicateUtil {
    /**
     *  根据 实体类的key 判断集合中是否有重复的数据，仅返回不重复的数据
     */
    public static <T> Predicate<T> distinct(Function<? super T, ?> key) {
        Map<Object,Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(key.apply(t), Boolean.TRUE) == null;
    }

    /**
     *  根据 实体类的key 判断集合中是否有重复的数据，仅返回重复的数据
     */
    public static <T> Predicate<T> duplicate(Function<? super T, ?> key) {
        Map<Object,Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(key.apply(t), Boolean.TRUE) != null;
    }

}