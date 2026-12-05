package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.crpto.CryptoUntils;
import org.example.crpto.KeyDeriver;
import org.example.stores.EntryDao;
import org.example.stores.MetaDao;
import org.example.stores.ValutEntry;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;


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

    public void lock()
    {
        this.sessionkey=null;

    }

    public boolean isUnlocked()
    {
        return sessionkey!=null;
    }

    public void exportEncryptedData(String filePath,String backupPassword)
    {
        if(sessionkey==null)
        {
            throw new RuntimeException("请先解锁密码本");
        }
        try{
            List<ValutEntry> allEntries = entryDao.findAll();
            for(ValutEntry entry:allEntries)
            {
                byte[] blob=entryDao.findPasswordBlobById(entry.getId());
                if(blob!=null)
                {
                    entry.setPassword(CryptoUntils.decrypt(sessionkey,blob));


                }
            }
            ObjectMapper mapper=new ObjectMapper();
            String json=mapper.writeValueAsString(allEntries);
            byte[] backupSalt=KeyDeriver.generateSalt();
            SecretKey backupKey=KeyDeriver.deriveKey(backupPassword,backupSalt);
            byte[] encryptedJson=CryptoUntils.encrypt(backupKey,json);

            java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate(backupSalt.length + encryptedJson.length);
            buffer.put(backupSalt);
            buffer.put(encryptedJson);

            java.nio.file.Files.write(java.nio.file.Paths.get(filePath), buffer.array());



        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public void importEncryptedData(String filePath,String backupPassword)
    {
        try {
            byte[] fileData=java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath));
            if(fileData.length<=16)
            {
                throw new RuntimeException("文件内容格式错误");

            }
            java.nio.ByteBuffer buffer = java.nio.ByteBuffer.wrap(fileData);
            byte[] backupSalt = new byte[16];
            buffer.get(backupSalt);
            byte[] encryptedJson = new byte[buffer.remaining()];
            buffer.get(encryptedJson);
            SecretKey backupKey=KeyDeriver.deriveKey(backupPassword,backupSalt);
            String json = CryptoUntils.decrypt(backupKey, encryptedJson);
            ObjectMapper mapper=new ObjectMapper();

            com.fasterxml.jackson.core.type.TypeReference<List<ValutEntry>> typeRef = new com.fasterxml.jackson.core.type.TypeReference<>() {};
            List<ValutEntry> importedEntries = mapper.readValue(json, typeRef);

            for (ValutEntry entry : importedEntries) {
                if (sessionkey == null) throw new RuntimeException("请先登录当前密码本再导入！");
                byte[] newBlob = CryptoUntils.encrypt(sessionkey, entry.getPassword());
                entryDao.insert(entry, newBlob);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }



}
