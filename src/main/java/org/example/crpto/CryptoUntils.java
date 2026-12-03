package org.example.crpto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public final class CryptoUntils {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;

    private static final int TAG_LENGTH = 128;

    private static final SecureRandom RANDOM=new SecureRandom();

    private CryptoUntils(){};

    public static byte[] encrypt(SecretKey key,String plaintext){
        try{
            byte[] iv=new byte[IV_LENGTH];
            RANDOM.nextBytes(iv);

            Cipher cipher=Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE,key,new GCMParameterSpec(TAG_LENGTH,iv));
            byte[] cipherText=cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer=ByteBuffer.allocate(iv.length + cipherText.length);
            buffer.put(iv);
            buffer.put(cipherText);

            return buffer.array();

        } catch (Exception e) {
            throw new RuntimeException("加密失败",e);
        }

    }

    public static String decrypt(SecretKey key,byte[] encryptedData)
    {
        try{
            ByteBuffer buffer=ByteBuffer.wrap(encryptedData);
            byte[]iv=new byte[IV_LENGTH];
            buffer.get(iv);

            byte[] cipherText=new byte[buffer.remaining()];
            buffer.get(cipherText);

            Cipher cipher=Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(TAG_LENGTH,iv));

            byte[] plainBytes=cipher.doFinal(cipherText);
            return new String(plainBytes,StandardCharsets.UTF_8);


        }catch (Exception e)
        {
            throw new RuntimeException("解密失败",e);
        }
    }

}
