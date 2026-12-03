package org.example.service;

import org.example.crpto.CryptoUntils;
import org.example.crpto.KeyDeriver;
import org.example.stores.EntryDao;
import org.example.stores.MetaDao;
import org.example.stores.ValutEntry;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.util.List;

public class VaultService {
    private final MetaDao metaDao =new MetaDao();

    private SecretKey sessionkey;

    private static final String VERIFIER_TEXT = "vault-verifier-v1";

    private final EntryDao entryDao =new EntryDao();

    public void init(String masterpassword)
    {
        if(metaDao.hasMeta())
        {
            throw new RuntimeException("密码本已经初始化过了，请勿重复操作！");

        }
        byte[] salt= KeyDeriver.generateSalt();

        sessionkey=KeyDeriver.deriveKey(masterpassword,salt);

        byte[] verifier= CryptoUntils.encrypt(sessionkey,VERIFIER_TEXT);

        metaDao.saveMeta(salt,verifier);

        System.out.println("密码本初始化成功");

    }

    public boolean unlock(String masterpassword)
    {
        MetaDao.MetaData meta=metaDao.loadMeta();
        if(meta == null)
        {
            throw new RuntimeException("密码本还为初始化");
        }

        SecretKey testKey=KeyDeriver.deriveKey(masterpassword,meta.salt);

        try{
            String decrypted=CryptoUntils.decrypt(testKey,meta.verifier);
            if(VERIFIER_TEXT.equals(decrypted))
            {
                this.sessionkey=testKey;
                System.out.println("解锁成功");
                return true;

            }
        } catch (Exception e)
        {

        }
        System.out.println("主密码错误");
        return false;

    }
    public SecretKey getSessionkey()
    {
        if(sessionkey==null)
        {
            throw new RuntimeException("请先解锁");
        }
        return sessionkey;


    }

    public List<ValutEntry> findAll()
    {
        if(sessionkey==null)
        {
            throw new RuntimeException("请先解锁密码本");
        }
        return entryDao.findAll();
    }

    public String getDecryptedPasswordById(long id)
    {
        if(sessionkey==null)
        {
            throw new RuntimeException("请先解锁密码本");
        }
        byte[] passwordBlob=entryDao.findPasswordBlobById(id);
        if(passwordBlob==null)
        {
            throw new RuntimeException("密码条目不存在");
        }
        return CryptoUntils.decrypt(sessionkey,passwordBlob);

    }

    public void deleteEntry(long entryId) {
        if (sessionkey == null) {
            throw new RuntimeException("请先解锁密码本！");
        }
        entryDao.deleteById(entryId);
    }

    public void addEntry(String title, String username, String plainPassword, String url, String note) {
        if (sessionkey == null) {
            throw new RuntimeException("请先解锁密码本！");
        }

        long createdAt=System.currentTimeMillis();
        long updatedAt=System.currentTimeMillis();

        byte[] encryptedBlob = CryptoUntils.encrypt(sessionkey, plainPassword);

        ValutEntry entry = new ValutEntry(title, username, url, note,createdAt,updatedAt);


        entryDao.insert(entry, encryptedBlob);

        System.out.println("密码已安全保存：" + title);
    }

    public String generateRandomPassword(int length)
    {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()";
        SecureRandom random=new SecureRandom();
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<length;i++)
        {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();


    }



}
