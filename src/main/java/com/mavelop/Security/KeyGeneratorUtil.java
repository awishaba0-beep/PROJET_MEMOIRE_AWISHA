package com.mavelop.Security;

import java.security.*;

public class KeyGeneratorUtil {

    public static KeyPair generateRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048); // clé de 2048 bits
        return generator.generateKeyPair();
    }

}
