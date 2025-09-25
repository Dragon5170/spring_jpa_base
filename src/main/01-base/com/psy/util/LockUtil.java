package com.psy.util;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * @author G./2019/5/25 9:13
 */
public class LockUtil {
    static ConcurrentSkipListSet<String> lockSet = new ConcurrentSkipListSet<>();

    public static boolean lock(String key) {
        if(lockSet.contains(key)) {
            return false;
        }

        lockSet.add(key);
        return true;
    }

    public static void unlock(String key) {
        lockSet.remove(key);
    }
}
