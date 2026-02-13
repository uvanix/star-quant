package com.starquant.core.util;

import org.junit.jupiter.api.Test;

class AesUtilTest {

    @Test
    public void test() {
        String data = "Hello World!";

        String encrypted = AesUtil.encrypt(data);
        System.out.println("加密后: " + encrypted);

        String decrypted = AesUtil.decrypt(encrypted);
        System.out.println("解密后: " + decrypted);
    }
}
