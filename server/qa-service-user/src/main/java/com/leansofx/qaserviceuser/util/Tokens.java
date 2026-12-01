package com.leansofx.qaserviceuser.util;

import java.security.SecureRandom;
import java.util.UUID;

public final class Tokens {

    private static final SecureRandom RANDOM = new SecureRandom();

    private Tokens() {
    }

    public static String generate() {
        return Long.toHexString(RANDOM.nextLong())
                + UUID.randomUUID().toString().replace("-", "")
                + Long.toHexString(RANDOM.nextLong());
    }
}
