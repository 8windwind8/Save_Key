package org.example.crpto;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

public final class KeyDeriver {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH = 16;

    private KeyDeriver() {};

    public static byte[] generateSalt()
    {
        byte []salt=new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;

    }

    public static SecretKey deriveKey(String masterPassword,byte[] salt)
    {
        PBEKeySpec spec=new PBEKeySpec(masterPassword.toCharArray(),salt,ITERATIONS,KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory=SecretKeyFactory.getInstance(ALGORITHM);
            SecretKey temp= factory.generateSecret(spec);
            return new SecretKeySpec(temp.getEncoded(),"AES");

        }catch (Exception e)
        {
            throw new RuntimeException("派生密钥失败",e);
        }finally {
            spec.clearPassword();
        }







    }





}
