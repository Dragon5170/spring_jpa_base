package com.psy.base;


import java.util.Map;

public interface FMap<K,V> extends Map<K,V> {

    FMap p(K key, V value);

    FMap add(K key, V value);

    FMap append(K key, V value);
}
