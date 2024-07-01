package com.zb.kl.util;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Random;
import java.util.UUID;

public class UuidUtil {

    private static final Random random;

    static {
        try {
            random = SecureRandom.getInstanceStrong();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getUuid() {
        return UUID.randomUUID().toString().replaceAll("-","");
    }


    public static long generateRandomId() {
        long timestamp = System.currentTimeMillis();
        long randomNum = generateRandomNumber(100000, 999999);

        long id = timestamp * 100000000 + randomNum;
        return id;
    }

    private static long generateRandomNumber(long min, long max) {
        return min + random.nextLong() % (max - min + 1);
    }
}
